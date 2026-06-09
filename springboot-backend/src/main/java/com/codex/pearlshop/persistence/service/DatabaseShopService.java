package com.codex.pearlshop.persistence.service;

import com.codex.pearlshop.admin.auth.AdminAuthTokenService;
import com.codex.pearlshop.admin.auth.AdminPasswordService;
import com.codex.pearlshop.admin.model.AdminModels;
import com.codex.pearlshop.common.api.PageResponse;
import com.codex.pearlshop.common.exception.BusinessException;
import com.codex.pearlshop.mini.auth.MiniSessionUser;
import com.codex.pearlshop.mini.auth.MiniUserContext;
import com.codex.pearlshop.mini.model.MiniModels;
import com.codex.pearlshop.mini.service.WechatMiniLoginService;
import com.codex.pearlshop.mini.service.WechatPayGatewayService;
import com.codex.pearlshop.persistence.entity.AddressEntity;
import com.codex.pearlshop.persistence.entity.AdminEntity;
import com.codex.pearlshop.persistence.entity.CartItemEntity;
import com.codex.pearlshop.persistence.entity.OrderEntity;
import com.codex.pearlshop.persistence.entity.OrderItemEntity;
import com.codex.pearlshop.persistence.entity.PayTransactionEntity;
import com.codex.pearlshop.persistence.entity.ProductEntity;
import com.codex.pearlshop.persistence.entity.UserEntity;
import com.codex.pearlshop.persistence.mapper.AddressMapper;
import com.codex.pearlshop.persistence.mapper.AdminMapper;
import com.codex.pearlshop.persistence.mapper.CartMapper;
import com.codex.pearlshop.persistence.mapper.CategoryMapper;
import com.codex.pearlshop.persistence.mapper.OrderItemMapper;
import com.codex.pearlshop.persistence.mapper.OrderMapper;
import com.codex.pearlshop.persistence.mapper.PayTransactionMapper;
import com.codex.pearlshop.persistence.mapper.ProductMapper;
import com.codex.pearlshop.persistence.mapper.UserMapper;
import com.wechat.pay.java.service.payments.model.Transaction;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class DatabaseShopService {

    private static final int ORDER_STATUS_PENDING_PAY = 0;
    private static final int ORDER_STATUS_PENDING_SHIP = 1;
    private static final int ORDER_STATUS_PENDING_RECEIVE = 2;
    private static final int ORDER_STATUS_COMPLETED = 3;
    private static final int ORDER_STATUS_CLOSED = 4;

    private static final int PAY_STATUS_UNPAID = 0;
    private static final int PAY_STATUS_PAID = 1;

    private final AdminMapper adminMapper;
    private final AdminAuthTokenService adminAuthTokenService;
    private final AdminPasswordService adminPasswordService;
    private final CategoryMapper categoryMapper;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;
    private final AddressMapper addressMapper;
    private final CartMapper cartMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final PayTransactionMapper payTransactionMapper;
    private final WechatMiniLoginService wechatMiniLoginService;
    private final WechatPayGatewayService wechatPayGatewayService;

    public DatabaseShopService(AdminMapper adminMapper,
                               AdminAuthTokenService adminAuthTokenService,
                               AdminPasswordService adminPasswordService,
                               CategoryMapper categoryMapper,
                               ProductMapper productMapper,
                               UserMapper userMapper,
                               AddressMapper addressMapper,
                               CartMapper cartMapper,
                               OrderMapper orderMapper,
                               OrderItemMapper orderItemMapper,
                               PayTransactionMapper payTransactionMapper,
                               WechatMiniLoginService wechatMiniLoginService,
                               WechatPayGatewayService wechatPayGatewayService) {
        this.adminMapper = adminMapper;
        this.adminAuthTokenService = adminAuthTokenService;
        this.adminPasswordService = adminPasswordService;
        this.categoryMapper = categoryMapper;
        this.productMapper = productMapper;
        this.userMapper = userMapper;
        this.addressMapper = addressMapper;
        this.cartMapper = cartMapper;
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.payTransactionMapper = payTransactionMapper;
        this.wechatMiniLoginService = wechatMiniLoginService;
        this.wechatPayGatewayService = wechatPayGatewayService;
    }

    public AdminModels.LoginVO adminLogin(AdminModels.LoginRequest request) {
        AdminEntity admin = adminMapper.findByUsername(request.username());
        if (admin == null) {
            throw new BusinessException("账号不存在");
        }
        if (!adminPasswordService.matches(request.password(), admin.getPassword())) {
            throw new BusinessException("密码错误");
        }
        if (!Integer.valueOf(1).equals(admin.getStatus())) {
            throw new BusinessException("账号已停用");
        }
        if (adminPasswordService.needsUpgrade(admin.getPassword())) {
            adminMapper.updatePassword(admin.getId(), adminPasswordService.encode(request.password()));
        }
        String token = adminAuthTokenService.generateToken(admin.getId(), admin.getUsername(), admin.getRoleCode());
        return new AdminModels.LoginVO(token, admin.getUsername(), List.of(admin.getRoleCode()));
    }

    public MiniModels.LoginVO miniLogin(String code) {
        return wechatMiniLoginService.login(code);
    }

    public List<MiniModels.CategoryVO> listCategories() {
        return categoryMapper.findAll().stream()
                .map(item -> new MiniModels.CategoryVO(item.getCategoryCode(), item.getName(), item.getDescription()))
                .toList();
    }

    public List<MiniModels.ProductVO> listMiniProducts(String categoryId, String keyword) {
        return productMapper.findMiniList(emptyToNull(categoryId), emptyToNull(keyword)).stream()
                .map(this::toMiniProduct)
                .toList();
    }

    public MiniModels.CartListVO getCart() {
        return buildCartList(cartMapper.findByUserId(currentUserId()));
    }

    @Transactional
    public MiniModels.CartListVO addCartItem(String productCode, int quantity) {
        ProductEntity product = requireProduct(productCode);
        if (!Boolean.TRUE.equals(product.getOnSale())) {
            throw new BusinessException("商品已下架");
        }

        Long userId = currentUserId();
        CartItemEntity existing = cartMapper.findByUserIdAndProductCode(userId, productCode);
        if (existing == null) {
            cartMapper.insert(userId, productCode, quantity);
        } else {
            cartMapper.updateQuantity(userId, productCode, existing.getQuantity() + quantity);
        }
        return getCart();
    }

    @Transactional
    public MiniModels.CartListVO updateCartItem(String productCode, int quantity) {
        requireProduct(productCode);
        Long userId = currentUserId();
        if (quantity <= 0) {
            cartMapper.deleteByUserIdAndProductCode(userId, productCode);
        } else {
            CartItemEntity existing = cartMapper.findByUserIdAndProductCode(userId, productCode);
            if (existing == null) {
                cartMapper.insert(userId, productCode, quantity);
            } else {
                cartMapper.updateQuantity(userId, productCode, quantity);
            }
        }
        return getCart();
    }

    public MiniModels.AddressVO getDefaultAddress() {
        AddressEntity entity = addressMapper.findDefaultByUserId(currentUserId());
        if (entity == null) {
            throw new BusinessException("默认地址不存在，请先保存地址");
        }
        return toMiniAddress(entity);
    }

    @Transactional
    public MiniModels.AddressVO saveDefaultAddress(MiniModels.AddressSaveRequest request) {
        Long userId = currentUserId();
        AddressEntity entity = addressMapper.findDefaultByUserId(userId);

        if (entity == null) {
            entity = new AddressEntity();
            entity.setUserId(userId);
        } else {
            addressMapper.clearDefault(userId);
        }

        entity.setReceiverName(request.receiverName());
        entity.setReceiverPhone(request.receiverPhone());
        entity.setProvince(request.province());
        entity.setCity(request.city());
        entity.setDistrict(request.district());
        entity.setDetailAddress(request.detailAddress());
        entity.setIsDefault(true);

        if (entity.getId() == null) {
            addressMapper.insert(entity);
        } else {
            addressMapper.update(entity);
        }
        return toMiniAddress(entity);
    }

    public List<MiniModels.OrderVO> listMiniOrders(String statusText) {
        Integer status = parseOrderStatus(statusText);
        return orderMapper.findMiniList(currentUserId(), status).stream()
                .map(this::toMiniOrder)
                .toList();
    }

    @Transactional
    public MiniModels.OrderVO createOrder(MiniModels.CreateOrderRequest request) {
        if (request.items() == null || request.items().isEmpty()) {
            throw new BusinessException("订单商品不能为空");
        }

        Long userId = currentUserId();
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItemEntity> items = new ArrayList<>();

        for (MiniModels.OrderSubmitItem submitItem : request.items()) {
            ProductEntity product = requireProduct(submitItem.productId());
            if (!Boolean.TRUE.equals(product.getOnSale())) {
                throw new BusinessException(product.getName() + " 已下架");
            }
            if (product.getStock() < submitItem.quantity()) {
                throw new BusinessException(product.getName() + " 库存不足");
            }

            OrderItemEntity item = new OrderItemEntity();
            item.setProductCode(product.getProductCode());
            item.setProductName(product.getName());
            item.setProductTag(product.getTag());
            item.setPrice(product.getPrice());
            item.setQuantity(submitItem.quantity());
            items.add(item);

            totalAmount = totalAmount.add(product.getPrice().multiply(BigDecimal.valueOf(submitItem.quantity())));
        }

        AddressEntity address = toAddressEntity(userId, request.address());

        OrderEntity order = new OrderEntity();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setTotalAmount(totalAmount);
        order.setPayAmount(totalAmount);
        order.setOrderStatus(ORDER_STATUS_PENDING_PAY);
        order.setPayStatus(PAY_STATUS_UNPAID);
        order.setSourceType("小程序");
        order.setReceiverName(address.getReceiverName());
        order.setReceiverPhone(address.getReceiverPhone());
        order.setReceiverAddress(joinAddress(address));
        order.setRemark(request.remark());
        order.setCreatedAt(LocalDateTime.now());
        orderMapper.insert(order);

        for (OrderItemEntity item : items) {
            item.setOrderId(order.getId());
            item.setOrderNo(order.getOrderNo());
            orderItemMapper.insert(item);
            cartMapper.deleteByUserIdAndProductCode(userId, item.getProductCode());
        }

        return toMiniOrder(orderMapper.findByOrderNo(order.getOrderNo()));
    }

    @Transactional
    public MiniModels.OrderVO updateMiniOrderStatus(String orderNo, String statusText) {
        OrderEntity order = requireOwnedOrder(orderNo);
        int targetStatus = orderStatusFromText(statusText);

        if (targetStatus == ORDER_STATUS_COMPLETED) {
            if (order.getOrderStatus() != ORDER_STATUS_PENDING_RECEIVE) {
                throw new BusinessException("当前订单不是待收货状态");
            }
            order.setOrderStatus(ORDER_STATUS_COMPLETED);
            orderMapper.updateStatus(order);
        } else if (targetStatus == ORDER_STATUS_CLOSED) {
            if (order.getOrderStatus() != ORDER_STATUS_PENDING_PAY) {
                throw new BusinessException("仅待支付订单可关闭");
            }
            if (wechatPayGatewayService.isEnabled()) {
                wechatPayGatewayService.closeOrder(order.getOrderNo());
            }
            order.setOrderStatus(ORDER_STATUS_CLOSED);
            orderMapper.updateStatus(order);
        } else {
            throw new BusinessException("当前状态不允许由客户端直接更新");
        }

        return toMiniOrder(orderMapper.findByOrderNo(order.getOrderNo()));
    }

    @Transactional
    public MiniModels.PayPrepareVO unifiedOrder(String orderNo) {
        OrderEntity order = requireOwnedOrder(orderNo);
        if (order.getOrderStatus() != ORDER_STATUS_PENDING_PAY || order.getPayStatus() != PAY_STATUS_UNPAID) {
            throw new BusinessException("当前订单不能发起支付");
        }

        MiniSessionUser currentUser = requireCurrentUser();
        String description = buildOrderDescription(order.getOrderNo());
        MiniModels.PayPrepareVO payPrepareVO = wechatPayGatewayService.prepay(order, currentUser.openId(), description);

        PayTransactionEntity transaction = payTransactionMapper.findByOrderNo(orderNo);
        if (transaction == null) {
            transaction = new PayTransactionEntity();
            transaction.setOrderNo(orderNo);
            transaction.setOpenid(currentUser.openId());
            transaction.setPrepayId(extractPrepayId(payPrepareVO.packageValue()));
            transaction.setTransactionNo(null);
            transaction.setPayAmount(order.getPayAmount());
            transaction.setPayStatus(PAY_STATUS_UNPAID);
            transaction.setTradeState("NOTPAY");
            transaction.setSuccessTime(null);
            transaction.setNotifyTime(null);
            transaction.setNotifyRaw(null);
            payTransactionMapper.insert(transaction);
        } else {
            transaction.setOpenid(currentUser.openId());
            transaction.setPrepayId(extractPrepayId(payPrepareVO.packageValue()));
            transaction.setPayAmount(order.getPayAmount());
            transaction.setPayStatus(PAY_STATUS_UNPAID);
            transaction.setTradeState("NOTPAY");
            payTransactionMapper.update(transaction);
        }

        return payPrepareVO;
    }

    @Transactional
    public void handlePaymentNotify(MiniModels.PaymentNotifyHeaders headers, String body) {
        Transaction transaction = wechatPayGatewayService.parseTransaction(headers, body);
        if (transaction.getTradeState() != Transaction.TradeStateEnum.SUCCESS) {
            return;
        }

        String orderNo = transaction.getOutTradeNo();
        OrderEntity order = requireOrder(orderNo);

        Integer totalFen = transaction.getAmount() == null ? null : transaction.getAmount().getTotal();
        if (totalFen == null || totalFen != order.getPayAmount().multiply(BigDecimal.valueOf(100L)).intValue()) {
            throw new BusinessException(400, "支付金额校验失败");
        }

        String openId = transaction.getPayer() == null ? null : transaction.getPayer().getOpenid();
        if (!StringUtils.hasText(openId)) {
            throw new BusinessException(400, "支付用户信息缺失");
        }

        PayTransactionEntity payment = payTransactionMapper.findByOrderNo(orderNo);
        if (payment != null && payment.getPayStatus() != null && payment.getPayStatus() == PAY_STATUS_PAID) {
            return;
        }

        markOrderPaid(order, payment, openId, transaction.getTransactionId(), "SUCCESS", parseSuccessTime(transaction.getSuccessTime()), body);
    }

    public List<AdminModels.SummaryCardVO> dashboardSummary() {
        return List.of(
                new AdminModels.SummaryCardVO("今日销售额", "¥ 18,628", "+12.8%", "success"),
                new AdminModels.SummaryCardVO("今日订单数", "286", "+8.3%", "primary"),
                new AdminModels.SummaryCardVO("待发货订单", "46", "-3.1%", "warning"),
                new AdminModels.SummaryCardVO("库存预警商品", "9", "+2", "danger")
        );
    }

    public AdminModels.DashboardOrderTrendVO dashboardOrderTrend() {
        return new AdminModels.DashboardOrderTrendVO(
                List.of("05-24", "05-25", "05-26", "05-27", "05-28", "05-29", "05-30", "05-31", "06-01", "06-02", "06-03", "06-04", "06-05", "06-06"),
                List.of(122, 138, 126, 165, 182, 201, 188, 223, 236, 228, 244, 252, 268, 286),
                List.of(96, 118, 104, 138, 156, 173, 168, 187, 195, 201, 214, 226, 241, 259)
        );
    }

    public AdminModels.DashboardSalesTrendVO dashboardSalesTrend() {
        return new AdminModels.DashboardSalesTrendVO(
                List.of("05-24", "05-25", "05-26", "05-27", "05-28", "05-29", "05-30", "05-31", "06-01", "06-02", "06-03", "06-04", "06-05", "06-06"),
                List.of(6200, 7150, 6890, 8220, 9060, 10150, 9800, 11360, 11980, 12420, 13240, 14680, 15990, 18628)
        );
    }

    public List<AdminModels.NamedValueVO> sourceDistribution() {
        return List.of(
                new AdminModels.NamedValueVO("首页分类页", 46),
                new AdminModels.NamedValueVO("搜索入口", 22),
                new AdminModels.NamedValueVO("老客复购", 18),
                new AdminModels.NamedValueVO("活动推荐", 9),
                new AdminModels.NamedValueVO("客服补单", 5)
        );
    }

    public List<AdminModels.NamedValueVO> categoryRanking() {
        return List.of(
                new AdminModels.NamedValueVO("9大色系补装", 662),
                new AdminModels.NamedValueVO("必选商品", 538),
                new AdminModels.NamedValueVO("纯豆+色号贴", 412),
                new AdminModels.NamedValueVO("点豆工具", 321),
                new AdminModels.NamedValueVO("黑白透肤补装", 188)
        );
    }

    public List<AdminModels.NamedValueVO> inventoryWarning() {
        return productMapper.findAdminList(null, null, "库存预警").stream()
                .limit(5)
                .map(item -> new AdminModels.NamedValueVO(item.getName(), item.getStock()))
                .toList();
    }

    public List<AdminModels.NamedValueVO> fulfillmentFunnel() {
        return List.of(
                new AdminModels.NamedValueVO("下单", 286),
                new AdminModels.NamedValueVO("支付成功", 259),
                new AdminModels.NamedValueVO("已发货", 214),
                new AdminModels.NamedValueVO("已签收", 196)
        );
    }

    public List<AdminModels.TodoItemVO> todoList() {
        return List.of(
                new AdminModels.TodoItemVO("待支付超时订单", 14),
                new AdminModels.TodoItemVO("待发货订单", 46),
                new AdminModels.TodoItemVO("库存低于 20 的商品", 9),
                new AdminModels.TodoItemVO("客服待跟进留言", 6),
                new AdminModels.TodoItemVO("今日新增用户", 39)
        );
    }

    public PageResponse<AdminModels.ProductPageItemVO> pageProducts(int pageNum, int pageSize, String keyword, String category, String status) {
        List<AdminModels.ProductPageItemVO> list = productMapper.findAdminList(emptyToNull(keyword), emptyToNull(category), emptyToNull(status)).stream()
                .map(this::toAdminProduct)
                .toList();
        return pageOf(list, pageNum, pageSize);
    }

    @Transactional
    public AdminModels.ProductPageItemVO saveProduct(AdminModels.ProductSaveRequest request) {
        ProductEntity entity = StringUtils.hasText(request.id()) ? productMapper.findByCode(request.id()) : null;
        boolean create = entity == null;
        if (create) {
            entity = new ProductEntity();
            entity.setProductCode(generateProductCode(request.categoryId()));
        }

        entity.setCategoryCode(request.categoryId());
        entity.setName(request.name());
        entity.setDescription(request.desc());
        entity.setPrice(parsePrice(request.price()));
        entity.setStock(request.stock());
        entity.setSales(request.sales());
        entity.setTag(request.tag());
        entity.setOnSale(request.onSale());

        if (create) {
            productMapper.insert(entity);
        } else {
            productMapper.update(entity);
        }

        return toAdminProduct(requireProduct(entity.getProductCode()));
    }

    @Transactional
    public AdminModels.ProductPageItemVO updateProductStatus(AdminModels.ProductStatusUpdateRequest request) {
        productMapper.updateOnSale(request.id(), request.onSale());
        return toAdminProduct(requireProduct(request.id()));
    }

    @Transactional
    public AdminModels.ProductPageItemVO updateProductStock(AdminModels.ProductStockUpdateRequest request) {
        productMapper.updateStock(request.id(), request.stock());
        return toAdminProduct(requireProduct(request.id()));
    }

    public PageResponse<AdminModels.OrderPageItemVO> pageOrders(int pageNum, int pageSize, String keyword, String payStatus, String orderStatus) {
        Integer payStatusCode = StringUtils.hasText(payStatus) ? payStatusFromText(payStatus) : null;
        Integer orderStatusCode = parseOrderStatus(orderStatus);

        List<AdminModels.OrderPageItemVO> list = orderMapper.findAdminList(emptyToNull(keyword), payStatusCode, orderStatusCode).stream()
                .map(this::toAdminOrder)
                .toList();
        return pageOf(list, pageNum, pageSize);
    }

    public AdminModels.OrderStatusTrendVO orderTrend() {
        return new AdminModels.OrderStatusTrendVO(
                List.of("05-31", "06-01", "06-02", "06-03", "06-04", "06-05", "06-06"),
                List.of(12, 9, 15, 8, 10, 11, 14),
                List.of(24, 28, 22, 31, 27, 29, 26),
                List.of(18, 21, 24, 22, 26, 23, 25),
                List.of(82, 95, 88, 102, 106, 118, 127)
        );
    }

    @Transactional
    public AdminModels.OrderPageItemVO deliverOrder(AdminModels.OrderDeliverRequest request) {
        OrderEntity order = requireOrder(request.orderNo());
        if (order.getOrderStatus() != ORDER_STATUS_PENDING_SHIP) {
            throw new BusinessException("当前订单不是待发货状态");
        }
        order.setOrderStatus(ORDER_STATUS_PENDING_RECEIVE);
        order.setDeliverTime(LocalDateTime.now());
        order.setLogisticsCompany(request.logisticsCompany());
        order.setLogisticsNo(request.logisticsNo());
        orderMapper.updateStatus(order);
        return toAdminOrder(orderMapper.findByOrderNo(order.getOrderNo()));
    }

    public PageResponse<AdminModels.UserPageItemVO> pageUsers(int pageNum, int pageSize, String keyword) {
        List<AdminModels.UserPageItemVO> list = userMapper.findAll(emptyToNull(keyword)).stream()
                .map(item -> new AdminModels.UserPageItemVO(
                        item.getId(),
                        item.getNickname(),
                        item.getPhone(),
                        item.getOrderCount(),
                        item.getLevel(),
                        item.getCity()
                ))
                .toList();
        return pageOf(list, pageNum, pageSize);
    }

    @Transactional
    protected void markOrderPaid(OrderEntity order,
                                 PayTransactionEntity transaction,
                                 String openId,
                                 String transactionId,
                                 String tradeState,
                                 LocalDateTime successTime,
                                 String notifyRaw) {
        if (order.getPayStatus() != null && order.getPayStatus() == PAY_STATUS_PAID) {
            return;
        }
        if (order.getOrderStatus() != ORDER_STATUS_PENDING_PAY) {
            throw new BusinessException("当前订单状态不允许支付成功");
        }

        List<OrderItemEntity> items = orderItemMapper.findByOrderNo(order.getOrderNo());
        for (OrderItemEntity item : items) {
            int affected = productMapper.decreaseStock(item.getProductCode(), item.getQuantity());
            if (affected == 0) {
                throw new BusinessException(item.getProductName() + " 支付时库存不足");
            }
        }

        order.setOrderStatus(ORDER_STATUS_PENDING_SHIP);
        order.setPayStatus(PAY_STATUS_PAID);
        order.setPayTime(successTime == null ? LocalDateTime.now() : successTime);
        orderMapper.updateStatus(order);
        userMapper.increaseOrderCount(order.getUserId());

        PayTransactionEntity entity = transaction == null ? new PayTransactionEntity() : transaction;
        if (transaction == null) {
            entity.setOrderNo(order.getOrderNo());
        }
        entity.setOpenid(openId);
        entity.setPrepayId(entity.getPrepayId());
        entity.setTransactionNo(transactionId);
        entity.setPayAmount(order.getPayAmount());
        entity.setPayStatus(PAY_STATUS_PAID);
        entity.setTradeState(tradeState);
        entity.setSuccessTime(order.getPayTime());
        entity.setNotifyTime(LocalDateTime.now());
        entity.setNotifyRaw(notifyRaw);

        if (transaction == null) {
            payTransactionMapper.insert(entity);
        } else {
            payTransactionMapper.update(entity);
        }
    }

    private ProductEntity requireProduct(String productCode) {
        ProductEntity product = productMapper.findByCode(productCode);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        return product;
    }

    private OrderEntity requireOrder(String orderNo) {
        OrderEntity order = orderMapper.findByOrderNo(orderNo);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        return order;
    }

    private OrderEntity requireOwnedOrder(String orderNo) {
        OrderEntity order = requireOrder(orderNo);
        if (!order.getUserId().equals(currentUserId())) {
            throw new BusinessException(403, "无权访问该订单");
        }
        return order;
    }

    private MiniSessionUser requireCurrentUser() {
        MiniSessionUser user = MiniUserContext.get();
        if (user == null || user.userId() == null) {
            throw new BusinessException(401, "未登录");
        }
        return user;
    }

    private Long currentUserId() {
        return requireCurrentUser().userId();
    }

    private MiniModels.ProductVO toMiniProduct(ProductEntity entity) {
        return new MiniModels.ProductVO(
                entity.getProductCode(),
                entity.getCategoryCode(),
                entity.getCategoryName(),
                entity.getName(),
                entity.getDescription(),
                formatAmount(entity.getPrice()),
                entity.getStock(),
                entity.getSales(),
                entity.getTag(),
                buildProductStatus(entity)
        );
    }

    private MiniModels.CartListVO buildCartList(List<CartItemEntity> entities) {
        List<MiniModels.CartItemVO> items = entities.stream()
                .map(item -> new MiniModels.CartItemVO(
                        item.getProductCode(),
                        item.getCategoryCode(),
                        item.getCategoryName(),
                        item.getName(),
                        item.getDescription(),
                        formatAmount(item.getPrice()),
                        item.getStock(),
                        item.getSales(),
                        item.getTag(),
                        item.getQuantity()
                ))
                .toList();

        int count = entities.stream().mapToInt(CartItemEntity::getQuantity).sum();
        BigDecimal amount = entities.stream()
                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new MiniModels.CartListVO(items, new MiniModels.CartSummaryVO(count, formatAmount(amount)));
    }

    private MiniModels.AddressVO toMiniAddress(AddressEntity entity) {
        return new MiniModels.AddressVO(
                entity.getId(),
                entity.getReceiverName(),
                entity.getReceiverPhone(),
                entity.getProvince(),
                entity.getCity(),
                entity.getDistrict(),
                entity.getDetailAddress(),
                entity.getIsDefault()
        );
    }

    private MiniModels.OrderVO toMiniOrder(OrderEntity order) {
        List<MiniModels.OrderItemVO> items = orderItemMapper.findByOrderNo(order.getOrderNo()).stream()
                .map(item -> new MiniModels.OrderItemVO(
                        item.getProductCode(),
                        item.getProductName(),
                        formatAmount(item.getPrice()),
                        item.getQuantity(),
                        item.getProductTag()
                ))
                .toList();

        return new MiniModels.OrderVO(
                order.getOrderNo(),
                order.getOrderNo(),
                orderStatusText(order.getOrderStatus()),
                payStatusText(order.getPayStatus()),
                formatAmount(order.getPayAmount()),
                formatDate(order.getCreatedAt()),
                order.getReceiverName(),
                order.getReceiverPhone(),
                order.getReceiverAddress(),
                items
        );
    }

    private AdminModels.ProductPageItemVO toAdminProduct(ProductEntity entity) {
        return new AdminModels.ProductPageItemVO(
                entity.getProductCode(),
                entity.getCategoryCode(),
                entity.getCategoryName(),
                entity.getName(),
                entity.getDescription(),
                formatAmount(entity.getPrice()),
                entity.getStock(),
                entity.getSales(),
                entity.getTag(),
                entity.getOnSale(),
                buildProductStatus(entity)
        );
    }

    private AdminModels.OrderPageItemVO toAdminOrder(OrderEntity order) {
        String summary = orderItemMapper.findByOrderNo(order.getOrderNo()).stream()
                .map(item -> item.getProductName() + " x" + item.getQuantity())
                .reduce((a, b) -> a + ", " + b)
                .orElse("");

        return new AdminModels.OrderPageItemVO(
                order.getOrderNo(),
                order.getReceiverName(),
                order.getReceiverPhone(),
                summary,
                formatAmount(order.getPayAmount()),
                payStatusText(order.getPayStatus()),
                orderStatusText(order.getOrderStatus()),
                formatDate(order.getCreatedAt()),
                order.getReceiverAddress()
        );
    }

    private <T> PageResponse<T> pageOf(List<T> source, int pageNum, int pageSize) {
        int safePageNum = Math.max(pageNum, 1);
        int safePageSize = Math.max(pageSize, 1);
        int fromIndex = Math.min((safePageNum - 1) * safePageSize, source.size());
        int toIndex = Math.min(fromIndex + safePageSize, source.size());
        return new PageResponse<>(source.size(), safePageNum, safePageSize, source.subList(fromIndex, toIndex));
    }

    private String buildProductStatus(ProductEntity entity) {
        if (!Boolean.TRUE.equals(entity.getOnSale())) {
            return "已下架";
        }
        if (entity.getStock() != null && entity.getStock() <= 20) {
            return "库存预警";
        }
        return "上架中";
    }

    private Integer orderStatusFromText(String text) {
        return switch (text) {
            case "待支付" -> ORDER_STATUS_PENDING_PAY;
            case "待发货" -> ORDER_STATUS_PENDING_SHIP;
            case "待收货" -> ORDER_STATUS_PENDING_RECEIVE;
            case "已完成" -> ORDER_STATUS_COMPLETED;
            case "已关闭" -> ORDER_STATUS_CLOSED;
            default -> throw new BusinessException("未知订单状态");
        };
    }

    private Integer parseOrderStatus(String text) {
        if (!StringUtils.hasText(text) || "全部".equals(text)) {
            return null;
        }
        return orderStatusFromText(text);
    }

    private Integer payStatusFromText(String text) {
        return switch (text) {
            case "已支付" -> PAY_STATUS_PAID;
            case "未支付" -> PAY_STATUS_UNPAID;
            default -> throw new BusinessException("未知支付状态");
        };
    }

    private String orderStatusText(Integer status) {
        return switch (status) {
            case ORDER_STATUS_PENDING_PAY -> "待支付";
            case ORDER_STATUS_PENDING_SHIP -> "待发货";
            case ORDER_STATUS_PENDING_RECEIVE -> "待收货";
            case ORDER_STATUS_COMPLETED -> "已完成";
            case ORDER_STATUS_CLOSED -> "已关闭";
            default -> "未知状态";
        };
    }

    private String payStatusText(Integer status) {
        return status != null && status == PAY_STATUS_PAID ? "已支付" : "未支付";
    }

    private String emptyToNull(String value) {
        return StringUtils.hasText(value) ? value : null;
    }

    private String generateOrderNo() {
        return DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS").format(LocalDateTime.now());
    }

    private String generateProductCode(String categoryId) {
        return categoryId + "-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toLowerCase(Locale.ROOT);
    }

    private AddressEntity toAddressEntity(Long userId, MiniModels.AddressSaveRequest request) {
        AddressEntity entity = new AddressEntity();
        entity.setUserId(userId);
        entity.setReceiverName(request.receiverName());
        entity.setReceiverPhone(request.receiverPhone());
        entity.setProvince(request.province());
        entity.setCity(request.city());
        entity.setDistrict(request.district());
        entity.setDetailAddress(request.detailAddress());
        entity.setIsDefault(false);
        return entity;
    }

    private String joinAddress(AddressEntity entity) {
        return entity.getProvince() + entity.getCity() + entity.getDistrict() + entity.getDetailAddress();
    }

    private BigDecimal parsePrice(String price) {
        return new BigDecimal(price).setScale(2, RoundingMode.HALF_UP);
    }

    private String formatAmount(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private String formatDate(LocalDateTime dateTime) {
        return dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    private String buildOrderDescription(String orderNo) {
        return "订单支付 " + orderNo;
    }

    private String extractPrepayId(String packageValue) {
        if (!StringUtils.hasText(packageValue)) {
            return null;
        }
        return packageValue.startsWith("prepay_id=") ? packageValue.substring("prepay_id=".length()) : packageValue;
    }

    private LocalDateTime parseSuccessTime(String successTime) {
        if (!StringUtils.hasText(successTime)) {
            return LocalDateTime.now();
        }
        return OffsetDateTime.parse(successTime).toLocalDateTime();
    }
}
