const store = require('../../utils/store')

Page({
  data: {
    form: {
      receiverName: '',
      receiverPhone: '',
      province: '',
      city: '',
      district: '',
      detailAddress: ''
    }
  },

  onShow() {
    this.setData({
      form: store.getDefaultAddress()
    })
  },

  handleInput(event) {
    const { field } = event.currentTarget.dataset
    const value = event.detail.value

    this.setData({
      [`form.${field}`]: value
    })
  },

  saveAddress() {
    store.saveDefaultAddress(this.data.form)
    wx.showToast({
      title: '地址已保存',
      icon: 'success'
    })
  }
})
