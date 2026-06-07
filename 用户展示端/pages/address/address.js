const api = require('../../utils/api')
const { authReasons } = require('../../utils/constants')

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

  async onShow() {
    const isLoggedIn = getApp().isLoggedIn()
    this.setData({ isLoggedIn })

    if (!isLoggedIn) {
      const loggedIn = await getApp().requireLogin({
        reason: authReasons.address,
        redirect: '/pages/address/address'
      })

      if (!loggedIn) {
        return
      }

      this.setData({ isLoggedIn: true })
    }

    await this.loadAddress()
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

    this.setData({
      [`form.${field}`]: value
    })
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
        title: '保存成功',
        icon: 'success'
      })

      setTimeout(() => {
        if (getCurrentPages().length > 1) {
          wx.navigateBack({ delta: 1 })
        }
      }, 300)
    } catch (error) {
      wx.showToast({
        title: error.message || '保存地址失败',
        icon: 'none'
      })
    }
  }
})
