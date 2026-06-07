const devConfig = require('./dev.js')
const prodConfig = require('./prod.js')

function getEnvVersion() {
  try {
    const accountInfo = wx.getAccountInfoSync()
    return accountInfo.miniProgram.envVersion || 'develop'
  } catch (error) {
    return 'develop'
  }
}

const envVersion = getEnvVersion()
const isProd = envVersion === 'release'
const runtimeConfig = isProd ? prodConfig : devConfig

module.exports = Object.assign({
  envVersion
}, runtimeConfig)
