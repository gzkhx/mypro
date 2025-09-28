package com.gzk.mypro.utils

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.provider.Settings
import java.security.MessageDigest
import java.util.*

/**
 * 设备唯一标识生成工具
 */
object DeviceIdUtil {
    /**
     * 获取设备唯一标识ID
     * @param context 上下文
     * @return 设备硬件标识
     */
    @SuppressLint("HardwareIds")
    fun getDeviceId(context: Context): String {
        val sbDeviceId = StringBuilder()
        
        try {
            // 获取AndroidId（无需权限）
            val androidId = getAndroidId(context)
            
            // 获取设备序列号（无需权限）
            val serial = getSERIAL()
            
            // 获取硬件uuid（根据硬件相关属性生成）
            val uuid = getDeviceUUID().replace("-", "")
            
            // 追加androidid
            if (androidId.isNotEmpty()) {
                sbDeviceId.append(androidId)
                sbDeviceId.append("|")
            }
            
            // 追加serial
            if (serial.isNotEmpty()) {
                sbDeviceId.append(serial)
                sbDeviceId.append("|")
            }
            
            // 追加硬件uuid
            if (uuid.isNotEmpty()) {
                sbDeviceId.append(uuid)
            }
            
            // 生成SHA1，统一DeviceId长度
            if (sbDeviceId.isNotEmpty()) {
                try {
                    val hash = getHashByString(sbDeviceId.toString())
                    val sha1 = bytesToHex(hash)
                    if (sha1.isNotEmpty()) {
                        // 返回最终的DeviceId
                        return sha1
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            
            // 如果以上硬件标识数据均无法获取，使用随机UUID
            return UUID.randomUUID().toString().replace("-", "")
        } catch (e: Exception) {
            e.printStackTrace()
            return UUID.randomUUID().toString().replace("-", "")
        }
    }
    
    /**
     * 获取设备的AndroidId
     * @param context 上下文
     * @return 设备的AndroidId
     */
    private fun getAndroidId(context: Context): String {
        try {
            return Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ANDROID_ID
            ) ?: ""
        } catch (e: Exception) {
            e.printStackTrace()
            return ""
        }
    }
    
    /**
     * 获取设备序列号
     * @return 设备序列号
     */
    private fun getSERIAL(): String {
        try {
            return Build.SERIAL
        } catch (e: Exception) {
            e.printStackTrace()
            return ""
        }
    }
    
    /**
     * 获取设备硬件uuid
     * 使用硬件信息计算出一个随机数
     * @return 设备硬件uuid
     */
    private fun getDeviceUUID(): String {
        try {
            val dev = "3883756" +
                    Build.BOARD.length % 10 +
                    Build.BRAND.length % 10 +
                    Build.DEVICE.length % 10 +
                    Build.HARDWARE.length % 10 +
                    Build.ID.length % 10 +
                    Build.MODEL.length % 10 +
                    Build.PRODUCT.length % 10 +
                    Build.SERIAL.length % 10
            
            return UUID(dev.hashCode().toLong(), Build.SERIAL.hashCode().toLong()).toString()
        } catch (e: Exception) {
            e.printStackTrace()
            return ""
        }
    }
    
    /**
     * 取SHA1
     * @param data 数据
     * @return 对应的hash值
     */
    private fun getHashByString(data: String): ByteArray {
        try {
            val messageDigest = MessageDigest.getInstance("SHA1")
            messageDigest.reset()
            messageDigest.update(data.toByteArray(charset("UTF-8")))
            return messageDigest.digest()
        } catch (e: Exception) {
            e.printStackTrace()
            return ByteArray(0)
        }
    }
    
    /**
     * 转16进制字符串
     * @param data 数据
     * @return 16进制字符串
     */
    private fun bytesToHex(data: ByteArray): String {
        val sb = StringBuilder()
        var stmp: String
        for (n in data.indices) {
            stmp = Integer.toHexString(data[n].toInt() and 0xFF)
            if (stmp.length == 1) {
                sb.append("0")
            }
            sb.append(stmp)
        }
        return sb.toString().uppercase(Locale.getDefault())
    }
} 