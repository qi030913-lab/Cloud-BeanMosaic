const api = require('../../utils/api')

Page({
  data: {
    isLoggedIn: false,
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
    const isLoggedIn = getApp().isLoggedIn()
    this.setData({ isLoggedIn })

    if (!isLoggedIn) {
      wx.showToast({
        title: '请先登录',
        icon: 'none'
      })
      setTimeout(() => {
        wx.navigateBack({
          delta: 1
        })
      }, 300)
      return
    }

    this.loadAddress()
  },

  async loadAddress() {
    try {
      const address = await api.getDefaultAddress()
      this.setData({
        form: {
          receiverName: address.receiverName || '',
          receiverPhone: address.receiverPhone || '',
          province: address.province || '',
          city: address.city || '',
          district: address.district || '',
          detailAddress: address.detailAddress || ''
        }
      })
    } catch (error) {
      this.setData({
        form: {
          receiverName: '',
          receiverPhone: '',
          province: '',
          city: '',
          district: '',
          detailAddress: ''
        }
      })
    }
  },

  handleInput(event) {
    const { field } = event.currentTarget.dataset
    const value = event.detail.value
    const updateData = {}

    updateData['form.' + field] = value

    this.setData(updateData)
  },

  async saveAddress() {
    const form = this.data.form
    const fields = ['receiverName', 'receiverPhone', 'province', 'city', 'district', 'detailAddress']
    const invalid = fields.some(field => !String(form[field] || '').trim())

    if (invalid) {
      wx.showToast({
        title: '请完整填写地址',
        icon: 'none'
      })
      return
    }

    try {
      await api.saveAddress({
        receiverName: form.receiverName.trim(),
        receiverPhone: form.receiverPhone.trim(),
        province: form.province.trim(),
        city: form.city.trim(),
        district: form.district.trim(),
        detailAddress: form.detailAddress.trim()
      })

      wx.showToast({
        title: '地址已保存',
        icon: 'success'
      })
    } catch (error) {
      wx.showToast({
        title: error.message || '保存地址失败',
        icon: 'none'
      })
    }
  }
})
