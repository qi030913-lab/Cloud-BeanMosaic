const devConfig = require('./dev')
const prodConfig = require('./prod')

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

module.exports = {
  envVersion,
  ...isProd ? prodConfig : devConfig
}
