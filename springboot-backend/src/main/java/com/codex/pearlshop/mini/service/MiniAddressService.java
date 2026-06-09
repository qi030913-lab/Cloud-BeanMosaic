package com.codex.pearlshop.mini.service;

import com.codex.pearlshop.common.exception.BusinessException;
import com.codex.pearlshop.mini.model.MiniAddressModels;
import com.codex.pearlshop.persistence.entity.AddressEntity;
import com.codex.pearlshop.persistence.mapper.AddressMapper;
import com.codex.pearlshop.shop.support.MiniSessionSupport;
import com.codex.pearlshop.shop.support.ShopAssembler;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MiniAddressService {

    private final AddressMapper addressMapper;
    private final MiniSessionSupport miniSessionSupport;
    private final ShopAssembler shopAssembler;

    public MiniAddressService(AddressMapper addressMapper,
                              MiniSessionSupport miniSessionSupport,
                              ShopAssembler shopAssembler) {
        this.addressMapper = addressMapper;
        this.miniSessionSupport = miniSessionSupport;
        this.shopAssembler = shopAssembler;
    }

    public MiniAddressModels.AddressVO getDefaultAddress() {
        AddressEntity entity = addressMapper.findDefaultByUserId(miniSessionSupport.currentUserId());
        if (entity == null) {
            throw new BusinessException("默认地址不存在，请先保存地址");
        }
        return shopAssembler.toMiniAddress(entity);
    }

    @Transactional
    public MiniAddressModels.AddressVO saveDefaultAddress(MiniAddressModels.AddressSaveRequest request) {
        Long userId = miniSessionSupport.currentUserId();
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
        return shopAssembler.toMiniAddress(entity);
    }
}
