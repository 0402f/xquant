import OSS from 'ali-oss'

const { ALIYUN_OSS_AK, ALIYUN_OSS_SK, ALIYUN_OSS_BUCKET, ALIYUN_OSS_ENDPOINT } = process.env
if (!ALIYUN_OSS_AK || !ALIYUN_OSS_SK) {
  console.error('缺少 OSS 凭据环境变量（ALIYUN_OSS_AK / ALIYUN_OSS_SK）')
  process.exit(1)
}

const prefix = process.argv[2] || 'xquant/gallery/'
const client = new OSS({
  accessKeyId: ALIYUN_OSS_AK,
  accessKeySecret: ALIYUN_OSS_SK,
  bucket: ALIYUN_OSS_BUCKET || 'xquantx',
  endpoint: ALIYUN_OSS_ENDPOINT || 'oss-cn-hangzhou.aliyuncs.com'
})

let token = undefined
let deleted = 0
do {
  const res = await client.listV2({ prefix, 'max-keys': 1000, continuationToken: token })
  const names = (res.objects || []).map((o) => o.name)
  if (names.length) {
    await client.deleteMulti(names, { quiet: true })
    deleted += names.length
    console.log('deleted', deleted)
  }
  token = res.nextContinuationToken
} while (token)

console.log('OSS 清理完成，共删除对象：' + deleted)
