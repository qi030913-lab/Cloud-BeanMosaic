package com.codex.pearlshop.store;

import com.codex.pearlshop.admin.model.AdminModels;
import com.codex.pearlshop.common.api.PageResponse;
import com.codex.pearlshop.common.exception.BusinessException;
import com.codex.pearlshop.mini.model.MiniModels;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Component
public class MockDataStore {

    private static final String ORDER_STATUS_PENDING_PAYMENT = "待支付";
    private static final String ORDER_STATUS_PENDING_SHIPMENT = "待发货";
    private static final String ORDER_STATUS_PENDING_RECEIVE = "待收货";
    private static final String ORDER_STATUS_COMPLETED = "已完成";
    private static final String ORDER_STATUS_CLOSED = "已关闭";
    private static final String PAY_STATUS_PAID = "已支付";
    private static final String PAY_STATUS_UNPAID = "未支付";

    private final Map<String, MiniModels.CategoryVO> categories = new LinkedHashMap<>();
    private final Map<String, ProductSnapshot> products = new LinkedHashMap<>();
    private final List<MiniModels.CartItemVO> cartItems = new ArrayList<>();
    private final List<OrderSnapshot> orders = new ArrayList<>();
    private final List<AdminModels.UserPageItemVO> users = new ArrayList<>();
    private final AtomicInteger orderSequence = new AtomicInteger(100);

    private MiniModels.AddressVO defaultAddress;

    @PostConstruct
    public void init() {
        seedCategories();
        seedProducts();
        seedAddress();
        seedOrders();
        seedUsers();
    }

    public synchronized List<MiniModels.CategoryVO> listCategories() {
        return new ArrayList<>(categories.values());
    }

    public synchronized List<MiniModels.ProductVO> listMiniProducts(String categoryId, String keyword) {
        return products.values().stream()
                .filter(ProductSnapshot::isOnSale)
                .filter(product -> !StringUtils.hasText(categoryId) || product.categoryId.equals(categoryId))
                .filter(product -> matchesKeyword(product.name, keyword) || matchesKeyword(product.desc, keyword))
                .sorted(Comparator.comparing(ProductSnapshot::categoryId).thenComparing(ProductSnapshot::sortOrder))
                .map(this::toMiniProduct)
                .toList();
    }

    public synchronized MiniModels.CartListVO getCart() {
        return new MiniModels.CartListVO(copyCartItems(), buildCartSummary(cartItems));
    }

    public synchronized MiniModels.CartListVO addCartItem(String productId, int quantity) {
        ProductSnapshot product = requireProduct(productId);
        MiniModels.CartItemVO existing = cartItems.stream()
                .filter(item -> Objects.equals(item.id(), productId))
                .findFirst()
                .orElse(null);

        if (existing == null) {
            cartItems.add(toCartItem(product, quantity));
        } else {
            cartItems.remove(existing);
            cartItems.add(toCartItem(product, existing.quantity() + quantity));
        }

        sortCartItems();
        return getCart();
    }

    public synchronized MiniModels.CartListVO updateCartItem(String productId, int quantity) {
        ProductSnapshot product = requireProduct(productId);
        cartItems.removeIf(item -> Objects.equals(item.id(), productId));
        if (quantity > 0) {
            cartItems.add(toCartItem(product, quantity));
        }
        sortCartItems();
        return getCart();
    }

    public synchronized MiniModels.AddressVO getDefaultAddress() {
        return defaultAddress;
    }

    public synchronized MiniModels.AddressVO saveDefaultAddress(MiniModels.AddressSaveRequest request) {
        defaultAddress = new MiniModels.AddressVO(
                1L,
                request.receiverName(),
                request.receiverPhone(),
                request.province(),
                request.city(),
                request.district(),
                request.detailAddress(),
                true
        );
        return defaultAddress;
    }

    public synchronized List<MiniModels.OrderVO> listMiniOrders(String status) {
        return orders.stream()
                .map(this::toMiniOrder)
                .filter(order -> !StringUtils.hasText(status) || Objects.equals(order.status(), status))
                .toList();
    }

    public synchronized MiniModels.OrderVO createOrder(MiniModels.CreateOrderRequest request) {
        if (request.items() == null || request.items().isEmpty()) {
            throw new BusinessException("订单商品不能为空");
        }

        List<OrderLine> orderLines = new ArrayList<>();
        BigDecimal amount = BigDecimal.ZERO;

        for (MiniModels.OrderSubmitItem item : request.items()) {
            ProductSnapshot product = requireProduct(item.productId());
            if (!product.onSale) {
                throw new BusinessException(product.name + " 当前已下架");
            }
            if (product.stock < item.quantity()) {
                throw new BusinessException(product.name + " 库存不足");
            }

            orderLines.add(new OrderLine(product.id, product.name, product.tag, product.price, item.quantity()));
            amount = amount.add(product.price.multiply(BigDecimal.valueOf(item.quantity())));
        }

        String orderNo = nextOrderNo();
        OrderSnapshot order = new OrderSnapshot(
                orderNo,
                orderNo,
                ORDER_STATUS_PENDING_PAYMENT,
                PAY_STATUS_UNPAID,
                formatDate(LocalDateTime.now()),
                request.address().receiverName(),
                request.address().receiverPhone(),
                buildAddress(request.address()),
                request.remark(),
                orderLines
        );
        orders.add(0, order);
        clearCartForSubmittedProducts(request.items());
        return toMiniOrder(order);
    }

    public synchronized MiniModels.OrderVO updateMiniOrderStatus(String orderId, String targetStatus) {
        OrderSnapshot order = requireOrder(orderId);

        switch (targetStatus) {
            case ORDER_STATUS_PENDING_SHIPMENT -> markOrderPaid(order);
            case ORDER_STATUS_COMPLETED -> completeOrder(order);
            case ORDER_STATUS_CLOSED -> closeOrder(order);
            default -> throw new BusinessException("暂不支持的订单状态变更");
        }

        return toMiniOrder(order);
    }

    public synchronized MiniModels.PayPrepareVO preparePayment(String orderId) {
        OrderSnapshot order = requireOrder(orderId);
        return new MiniModels.PayPrepareVO(
                order.id,
                order.orderNo,
                formatAmount(calculateOrderAmount(order)),
                "wx-demo-appid",
                String.valueOf(System.currentTimeMillis() / 1000),
                UUID.randomUUID().toString().replace("-", "").substring(0, 16),
                "prepay_id=mock_prepay_" + order.orderNo,
                "RSA",
                "mock-signature",
                order.status
        );
    }

    public synchronized MiniModels.OrderVO mockPaySuccess(String orderId) {
        OrderSnapshot order = requireOrder(orderId);
        markOrderPaid(order);
        return toMiniOrder(order);
    }

    public synchronized AdminModels.LoginVO login(String username, String password) {
        return new AdminModels.LoginVO(
                "mock-jwt-token",
                username,
                List.of("SUPER_ADMIN")
        );
    }

    public synchronized List<AdminModels.SummaryCardVO> listSummaryCards() {
        return List.of(
                new AdminModels.SummaryCardVO("今日销售额", "¥ 18,628", "+12.8%", "success"),
                new AdminModels.SummaryCardVO("今日订单数", "286", "+8.3%", "primary"),
                new AdminModels.SummaryCardVO("待发货订单", "46", "-3.1%", "warning"),
                new AdminModels.SummaryCardVO("库存预警商品", "9", "+2", "danger")
        );
    }

    public synchronized AdminModels.DashboardOrderTrendVO getDashboardOrderTrend() {
        return new AdminModels.DashboardOrderTrendVO(
                List.of("05-24", "05-25", "05-26", "05-27", "05-28", "05-29", "05-30", "05-31", "06-01", "06-02", "06-03", "06-04", "06-05", "06-06"),
                List.of(122, 138, 126, 165, 182, 201, 188, 223, 236, 228, 244, 252, 268, 286),
                List.of(96, 118, 104, 138, 156, 173, 168, 187, 195, 201, 214, 226, 241, 259)
        );
    }

    public synchronized AdminModels.DashboardSalesTrendVO getDashboardSalesTrend() {
        return new AdminModels.DashboardSalesTrendVO(
                List.of("05-24", "05-25", "05-26", "05-27", "05-28", "05-29", "05-30", "05-31", "06-01", "06-02", "06-03", "06-04", "06-05", "06-06"),
                List.of(6200, 7150, 6890, 8220, 9060, 10150, 9800, 11360, 11980, 12420, 13240, 14680, 15990, 18628)
        );
    }

    public synchronized List<AdminModels.NamedValueVO> listSourceDistribution() {
        return List.of(
                new AdminModels.NamedValueVO("首页分类页", 46),
                new AdminModels.NamedValueVO("搜索入口", 22),
                new AdminModels.NamedValueVO("老客复购", 18),
                new AdminModels.NamedValueVO("活动推荐", 9),
                new AdminModels.NamedValueVO("客服补单", 5)
        );
    }

    public synchronized List<AdminModels.NamedValueVO> listCategoryRanking() {
        return List.of(
                new AdminModels.NamedValueVO("9大色系补装", 662),
                new AdminModels.NamedValueVO("必选商品", 538),
                new AdminModels.NamedValueVO("纯豆+色号贴", 412),
                new AdminModels.NamedValueVO("豆针工具", 321),
                new AdminModels.NamedValueVO("黑白透肤补装", 188)
        );
    }

    public synchronized List<AdminModels.NamedValueVO> listInventoryWarning() {
        return List.of(
                new AdminModels.NamedValueVO("E色系补装", 31),
                new AdminModels.NamedValueVO("透肤色补装", 22),
                new AdminModels.NamedValueVO("纯豆色号贴", 18),
                new AdminModels.NamedValueVO("精细镊子", 12),
                new AdminModels.NamedValueVO("豆针基础装", 9)
        );
    }

    public synchronized List<AdminModels.NamedValueVO> listFulfillmentFunnel() {
        return List.of(
                new AdminModels.NamedValueVO("下单", 286),
                new AdminModels.NamedValueVO("支付成功", 259),
                new AdminModels.NamedValueVO("已发货", 214),
                new AdminModels.NamedValueVO("已签收", 196)
        );
    }

    public synchronized List<AdminModels.TodoItemVO> listTodoItems() {
        return List.of(
                new AdminModels.TodoItemVO("待支付超时订单", 14),
                new AdminModels.TodoItemVO("待发货订单", 46),
                new AdminModels.TodoItemVO("库存低于 20 的商品", 9),
                new AdminModels.TodoItemVO("客服待跟进留言", 6),
                new AdminModels.TodoItemVO("今日新增用户", 39)
        );
    }

    public synchronized PageResponse<AdminModels.ProductPageItemVO> pageProducts(int pageNum, int pageSize, String keyword, String category, String status) {
        List<AdminModels.ProductPageItemVO> filtered = products.values().stream()
                .map(this::toAdminProduct)
                .filter(item -> !StringUtils.hasText(keyword) || matchesKeyword(item.name(), keyword))
                .filter(item -> !StringUtils.hasText(category) || Objects.equals(item.categoryId(), category) || Objects.equals(item.category(), category))
                .filter(item -> !StringUtils.hasText(status) || Objects.equals(item.status(), status))
                .toList();
        return pageOf(filtered, pageNum, pageSize);
    }

    public synchronized AdminModels.ProductPageItemVO saveProduct(AdminModels.ProductSaveRequest request) {
        String categoryName = resolveCategoryName(request.categoryId(), request.category());
        ProductSnapshot product;

        if (StringUtils.hasText(request.id()) && products.containsKey(request.id())) {
            product = products.get(request.id());
        } else {
            product = new ProductSnapshot();
            product.id = buildProductId(request.categoryId());
            product.sortOrder = products.size() + 1;
        }

        product.categoryId = request.categoryId();
        product.categoryName = categoryName;
        product.name = request.name();
        product.desc = request.desc();
        product.price = parsePrice(request.price());
        product.stock = request.stock();
        product.sales = request.sales();
        product.tag = request.tag();
        product.onSale = request.onSale();
        products.put(product.id, product);

        return toAdminProduct(product);
    }

    public synchronized AdminModels.ProductPageItemVO updateProductStatus(AdminModels.ProductStatusUpdateRequest request) {
        ProductSnapshot product = requireProduct(request.id());
        product.onSale = request.onSale();
        return toAdminProduct(product);
    }

    public synchronized AdminModels.ProductPageItemVO updateProductStock(AdminModels.ProductStockUpdateRequest request) {
        ProductSnapshot product = requireProduct(request.id());
        product.stock = request.stock();
        refreshCartProductSnapshot(product);
        return toAdminProduct(product);
    }

    public synchronized PageResponse<AdminModels.OrderPageItemVO> pageOrders(int pageNum, int pageSize, String keyword, String payStatus, String orderStatus) {
        List<AdminModels.OrderPageItemVO> filtered = orders.stream()
                .map(this::toAdminOrder)
                .filter(item -> !StringUtils.hasText(keyword)
                        || matchesKeyword(item.orderNo(), keyword)
                        || matchesKeyword(item.phone(), keyword)
                        || matchesKeyword(item.userName(), keyword))
                .filter(item -> !StringUtils.hasText(payStatus) || Objects.equals(item.payStatus(), payStatus))
                .filter(item -> !StringUtils.hasText(orderStatus) || Objects.equals(item.orderStatus(), orderStatus))
                .toList();
        return pageOf(filtered, pageNum, pageSize);
    }

    public synchronized AdminModels.OrderStatusTrendVO getOrderStatusTrend() {
        return new AdminModels.OrderStatusTrendVO(
                List.of("05-31", "06-01", "06-02", "06-03", "06-04", "06-05", "06-06"),
                List.of(12, 9, 15, 8, 10, 11, 14),
                List.of(24, 28, 22, 31, 27, 29, 26),
                List.of(18, 21, 24, 22, 26, 23, 25),
                List.of(82, 95, 88, 102, 106, 118, 127)
        );
    }

    public synchronized AdminModels.OrderPageItemVO deliverOrder(AdminModels.OrderDeliverRequest request) {
        OrderSnapshot order = requireOrder(request.orderNo());
        if (!Objects.equals(order.status, ORDER_STATUS_PENDING_SHIPMENT)) {
            throw new BusinessException("当前订单不是待发货状态");
        }
        order.status = ORDER_STATUS_PENDING_RECEIVE;
        return toAdminOrder(order);
    }

    public synchronized PageResponse<AdminModels.UserPageItemVO> pageUsers(int pageNum, int pageSize, String keyword) {
        List<AdminModels.UserPageItemVO> filtered = users.stream()
                .filter(user -> !StringUtils.hasText(keyword)
                        || matchesKeyword(user.nickname(), keyword)
                        || matchesKeyword(user.phone(), keyword)
                        || matchesKeyword(user.city(), keyword))
                .toList();
        return pageOf(filtered, pageNum, pageSize);
    }

    private void seedCategories() {
        categories.put("must", new MiniModels.CategoryVO("must", "必选商品", "新手推荐"));
        categories.put("tools", new MiniModels.CategoryVO("tools", "豆针工具", "辅助工具"));
        categories.put("sorted", new MiniModels.CategoryVO("sorted", "已收纳拼豆", "即拿即用"));
        categories.put("unsorted", new MiniModels.CategoryVO("unsorted", "未收纳拼豆", "补货常用"));
        categories.put("labels", new MiniModels.CategoryVO("labels", "纯豆+色号贴", "单色补充"));
        categories.put("tones", new MiniModels.CategoryVO("tones", "9大色系补装", "热门色卡"));
        categories.put("special", new MiniModels.CategoryVO("special", "黑白透肤补装", "特殊色系"));
    }

    private void seedProducts() {
        addSeedProduct("must-1", "must", "必选商品", "B色系补装（32包）", "基础配色覆盖高，适合补库存", "32.00", 128, 316, "热销组合", true, 1);
        addSeedProduct("must-2", "must", "必选商品", "C色系补装（29包）", "常用冷色系，新手搭配更轻松", "29.00", 76, 188, "新手友好", true, 2);
        addSeedProduct("must-3", "must", "必选商品", "D色系补装（26包）", "深色系集中补充，适合细节阴影", "26.00", 53, 146, "活动推荐", true, 3);
        addSeedProduct("must-4", "must", "必选商品", "E色系补装（24包）", "粉紫色系常用套组，少女系作品高频", "24.00", 31, 94, "粉系热卖", true, 4);
        addSeedProduct("tool-1", "tools", "豆针工具", "豆针基础装", "常规点豆工具，一套可长期使用", "6.50", 9, 520, "工具", true, 5);
        addSeedProduct("tool-2", "tools", "豆针工具", "镊子精细装", "适合精细挪豆与局部修正", "8.80", 12, 204, "细节必备", true, 6);
        addSeedProduct("sorted-1", "sorted", "已收纳拼豆", "已收纳暖色拼豆套装", "按色号分装完成，拿到即可直接创作", "45.00", 25, 60, "收纳完成", true, 7);
        addSeedProduct("unsorted-1", "unsorted", "未收纳拼豆", "未收纳基础拼豆混装", "适合一次性补货，性价比高", "28.00", 56, 121, "补货装", true, 8);
        addSeedProduct("labels-1", "labels", "纯豆+色号贴", "纯豆+色号贴基础包", "单色补充，适合色号管理", "18.00", 18, 278, "常备", true, 9);
        addSeedProduct("tones-1", "tones", "9大色系补装", "9大色系综合补装", "覆盖高频创作场景，适合做主力库存", "69.00", 46, 154, "高复购", true, 10);
        addSeedProduct("special-1", "special", "黑白透肤补装", "黑白透肤色补装", "用于人物高光、肤色和边缘勾勒", "21.00", 22, 78, "特殊色", true, 11);
    }

    private void seedAddress() {
        defaultAddress = new MiniModels.AddressVO(
                1L,
                "张三",
                "13800001234",
                "上海市",
                "上海市",
                "浦东新区",
                "张江高科技园区 XX 路 88 号 5 楼",
                true
        );
    }

    private void seedOrders() {
        orders.add(new OrderSnapshot(
                "202606060004",
                "202606060004",
                ORDER_STATUS_PENDING_SHIPMENT,
                PAY_STATUS_PAID,
                "2026-06-06 18:20",
                "赵六",
                "13699887766",
                "上海市长宁区天山路 168 号",
                "",
                List.of(new OrderLine("tones-1", "9大色系综合补装", "高复购", parsePrice("69.00"), 1))
        ));
        orders.add(new OrderSnapshot(
                "202606060001",
                "202606060001",
                ORDER_STATUS_PENDING_PAYMENT,
                PAY_STATUS_UNPAID,
                "2026-06-06 21:20",
                "张三",
                "13800001234",
                "上海市浦东新区张江高科技园区 XX 路 88 号",
                "",
                List.of(
                        new OrderLine("must-1", "B色系补装（32包）", "热销组合", parsePrice("32.00"), 1),
                        new OrderLine("tool-1", "豆针基础装", "工具", parsePrice("6.50"), 2)
                )
        ));
        orders.add(new OrderSnapshot(
                "202606060002",
                "202606060002",
                ORDER_STATUS_PENDING_RECEIVE,
                PAY_STATUS_PAID,
                "2026-06-05 16:42",
                "李四",
                "13900005555",
                "上海市杨浦区国定东路 200 号",
                "",
                List.of(new OrderLine("must-2", "C色系补装（29包）", "新手友好", parsePrice("29.00"), 2))
        ));
        orders.add(new OrderSnapshot(
                "202606060003",
                "202606060003",
                ORDER_STATUS_COMPLETED,
                PAY_STATUS_PAID,
                "2026-06-04 11:05",
                "王五",
                "13712344321",
                "上海市徐汇区桂平路 66 号",
                "",
                List.of(new OrderLine("labels-1", "纯豆+色号贴基础包", "常备", parsePrice("18.00"), 1))
        ));
    }

    private void seedUsers() {
        users.add(new AdminModels.UserPageItemVO(1L, "豆豆手作用户", "13800001234", 12, "普通会员", "上海"));
        users.add(new AdminModels.UserPageItemVO(2L, "拼豆小屋", "13900005555", 8, "高频复购", "杭州"));
        users.add(new AdminModels.UserPageItemVO(3L, "像素创作社", "13712344321", 18, "核心客户", "苏州"));
    }

    private void addSeedProduct(String id, String categoryId, String categoryName, String name, String desc,
                                String price, int stock, int sales, String tag, boolean onSale, int sortOrder) {
        ProductSnapshot product = new ProductSnapshot();
        product.id = id;
        product.categoryId = categoryId;
        product.categoryName = categoryName;
        product.name = name;
        product.desc = desc;
        product.price = parsePrice(price);
        product.stock = stock;
        product.sales = sales;
        product.tag = tag;
        product.onSale = onSale;
        product.sortOrder = sortOrder;
        products.put(product.id, product);
    }

    private ProductSnapshot requireProduct(String productId) {
        ProductSnapshot product = products.get(productId);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        return product;
    }

    private OrderSnapshot requireOrder(String orderId) {
        return orders.stream()
                .filter(order -> Objects.equals(order.id, orderId) || Objects.equals(order.orderNo, orderId))
                .findFirst()
                .orElseThrow(() -> new BusinessException("订单不存在"));
    }

    private void markOrderPaid(OrderSnapshot order) {
        if (Objects.equals(order.payStatus, PAY_STATUS_PAID) && Objects.equals(order.status, ORDER_STATUS_PENDING_SHIPMENT)) {
            return;
        }
        if (!Objects.equals(order.status, ORDER_STATUS_PENDING_PAYMENT)) {
            throw new BusinessException("当前订单不能发起支付");
        }
        order.payStatus = PAY_STATUS_PAID;
        order.status = ORDER_STATUS_PENDING_SHIPMENT;
        for (OrderLine line : order.items) {
            ProductSnapshot product = requireProduct(line.productId);
            if (product.stock < line.quantity) {
                throw new BusinessException(product.name + " 支付时库存不足");
            }
        }
        for (OrderLine line : order.items) {
            ProductSnapshot product = requireProduct(line.productId);
            product.stock -= line.quantity;
            product.sales += line.quantity;
            refreshCartProductSnapshot(product);
        }
    }

    private void completeOrder(OrderSnapshot order) {
        if (!Objects.equals(order.status, ORDER_STATUS_PENDING_RECEIVE)) {
            throw new BusinessException("当前订单不是待收货状态");
        }
        order.status = ORDER_STATUS_COMPLETED;
    }

    private void closeOrder(OrderSnapshot order) {
        if (!Objects.equals(order.status, ORDER_STATUS_PENDING_PAYMENT)) {
            throw new BusinessException("仅待支付订单可关闭");
        }
        order.status = ORDER_STATUS_CLOSED;
    }

    private void clearCartForSubmittedProducts(List<MiniModels.OrderSubmitItem> items) {
        List<String> productIds = items.stream().map(MiniModels.OrderSubmitItem::productId).toList();
        cartItems.removeIf(item -> productIds.contains(item.id()));
    }

    private void refreshCartProductSnapshot(ProductSnapshot product) {
        List<MiniModels.CartItemVO> refreshed = cartItems.stream()
                .map(item -> Objects.equals(item.id(), product.id) ? toCartItem(product, item.quantity()) : item)
                .toList();
        cartItems.clear();
        cartItems.addAll(refreshed);
    }

    private void sortCartItems() {
        cartItems.sort(Comparator.comparing(MiniModels.CartItemVO::categoryId).thenComparing(MiniModels.CartItemVO::id));
    }

    private MiniModels.ProductVO toMiniProduct(ProductSnapshot product) {
        return new MiniModels.ProductVO(
                product.id,
                product.categoryId,
                product.categoryName,
                product.name,
                product.desc,
                formatAmount(product.price),
                product.stock,
                product.sales,
                product.tag,
                product.onSale ? "上架中" : "已下架"
        );
    }

    private MiniModels.CartItemVO toCartItem(ProductSnapshot product, int quantity) {
        return new MiniModels.CartItemVO(
                product.id,
                product.categoryId,
                product.categoryName,
                product.name,
                product.desc,
                formatAmount(product.price),
                product.stock,
                product.sales,
                product.tag,
                quantity
        );
    }

    private MiniModels.CartSummaryVO buildCartSummary(List<MiniModels.CartItemVO> items) {
        int count = items.stream().mapToInt(MiniModels.CartItemVO::quantity).sum();
        BigDecimal amount = items.stream()
                .map(item -> parsePrice(item.price()).multiply(BigDecimal.valueOf(item.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new MiniModels.CartSummaryVO(count, formatAmount(amount));
    }

    private List<MiniModels.CartItemVO> copyCartItems() {
        return new ArrayList<>(cartItems);
    }

    private MiniModels.OrderVO toMiniOrder(OrderSnapshot order) {
        return new MiniModels.OrderVO(
                order.id,
                order.orderNo,
                order.status,
                order.payStatus,
                formatAmount(calculateOrderAmount(order)),
                order.createdAt,
                order.receiverName,
                order.receiverPhone,
                order.receiverAddress,
                order.items.stream()
                        .map(item -> new MiniModels.OrderItemVO(
                                item.productId,
                                item.name,
                                formatAmount(item.price),
                                item.quantity,
                                item.tag
                        ))
                        .toList()
        );
    }

    private AdminModels.ProductPageItemVO toAdminProduct(ProductSnapshot product) {
        return new AdminModels.ProductPageItemVO(
                product.id,
                product.categoryId,
                product.categoryName,
                product.name,
                product.desc,
                formatAmount(product.price),
                product.stock,
                product.sales,
                product.tag,
                product.onSale,
                productStatusText(product)
        );
    }

    private AdminModels.OrderPageItemVO toAdminOrder(OrderSnapshot order) {
        String summary = order.items.stream()
                .map(item -> item.name + " x" + item.quantity)
                .collect(Collectors.joining("，"));
        return new AdminModels.OrderPageItemVO(
                order.orderNo,
                order.receiverName,
                order.receiverPhone,
                summary,
                formatAmount(calculateOrderAmount(order)),
                order.payStatus,
                order.status,
                order.createdAt,
                order.receiverAddress
        );
    }

    private String productStatusText(ProductSnapshot product) {
        if (!product.onSale) {
            return "已下架";
        }
        if (product.stock <= 20) {
            return "库存预警";
        }
        return "上架中";
    }

    private String nextOrderNo() {
        return DateTimeFormatter.ofPattern("yyyyMMddHHmmss").format(LocalDateTime.now()) + orderSequence.incrementAndGet();
    }

    private String buildProductId(String categoryId) {
        return categoryId + "-" + (products.size() + 1);
    }

    private String resolveCategoryName(String categoryId, String categoryName) {
        MiniModels.CategoryVO category = categories.get(categoryId);
        if (category != null) {
            return category.name();
        }
        if (StringUtils.hasText(categoryName)) {
            return categoryName;
        }
        throw new BusinessException("分类不存在");
    }

    private boolean matchesKeyword(String source, String keyword) {
        return StringUtils.hasText(source)
                && StringUtils.hasText(keyword)
                && source.toLowerCase(Locale.ROOT).contains(keyword.toLowerCase(Locale.ROOT));
    }

    private String buildAddress(MiniModels.AddressSaveRequest address) {
        return address.province() + address.city() + address.district() + address.detailAddress();
    }

    private String formatDate(LocalDateTime dateTime) {
        return dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    private BigDecimal calculateOrderAmount(OrderSnapshot order) {
        return order.items.stream()
                .map(item -> item.price.multiply(BigDecimal.valueOf(item.quantity)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal parsePrice(String price) {
        return new BigDecimal(price).setScale(2, RoundingMode.HALF_UP);
    }

    private String formatAmount(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private <T> PageResponse<T> pageOf(List<T> source, int pageNum, int pageSize) {
        int safePageNum = Math.max(pageNum, 1);
        int safePageSize = Math.max(pageSize, 1);
        int fromIndex = Math.min((safePageNum - 1) * safePageSize, source.size());
        int toIndex = Math.min(fromIndex + safePageSize, source.size());
        return new PageResponse<>(source.size(), safePageNum, safePageSize, source.subList(fromIndex, toIndex));
    }

    private static final class ProductSnapshot {
        private String id;
        private String categoryId;
        private String categoryName;
        private String name;
        private String desc;
        private BigDecimal price;
        private int stock;
        private int sales;
        private String tag;
        private boolean onSale;
        private int sortOrder;

        private String categoryId() {
            return categoryId;
        }

        private int sortOrder() {
            return sortOrder;
        }

        private boolean isOnSale() {
            return onSale;
        }
    }

    private static final class OrderSnapshot {
        private final String id;
        private final String orderNo;
        private String status;
        private String payStatus;
        private final String createdAt;
        private final String receiverName;
        private final String receiverPhone;
        private final String receiverAddress;
        private final String remark;
        private final List<OrderLine> items;

        private OrderSnapshot(String id, String orderNo, String status, String payStatus, String createdAt,
                              String receiverName, String receiverPhone, String receiverAddress,
                              String remark, List<OrderLine> items) {
            this.id = id;
            this.orderNo = orderNo;
            this.status = status;
            this.payStatus = payStatus;
            this.createdAt = createdAt;
            this.receiverName = receiverName;
            this.receiverPhone = receiverPhone;
            this.receiverAddress = receiverAddress;
            this.remark = remark;
            this.items = new ArrayList<>(items);
        }
    }

    private static final class OrderLine {
        private final String productId;
        private final String name;
        private final String tag;
        private final BigDecimal price;
        private final int quantity;

        private OrderLine(String productId, String name, String tag, BigDecimal price, int quantity) {
            this.productId = productId;
            this.name = name;
            this.tag = tag;
            this.price = price;
            this.quantity = quantity;
        }
    }
}
