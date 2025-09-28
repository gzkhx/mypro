package com.gzk.mypro.utils

import android.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * AES CBC模式加密工具类
 * 概述：AES高级加密标准，是对称密钥加密中最流行的算法之一；
 *       工作模式包括：ECB、CBC、CTR、OFB、CFB；
 * 使用范围：该工具类仅支持CBC模式下的：
 *              填充：PKCS5PADDING
 *              数据块：128位
 *              密码（key）：32字节长度
 *              偏移量（iv）：16字节长度
 *              输出：Base64编码
 *              字符集：UTF-8
 */
object AESCBCUtil {

    /**
     * 加密方法
     * @param data 待加密的数据
     * @param key 加密密钥
     * @param iv 初始化向量
     * @return 加密后的Base64字符串
     */
    fun encrypt(data: String, key: String, iv: String): String {
        try {
            // 创建初始化向量
            val ivParameterSpec = IvParameterSpec(iv.toByteArray(Charsets.UTF_8))

            // 创建密钥
            val secretKeySpec = SecretKeySpec(key.toByteArray(Charsets.UTF_8), "AES")

            // 初始化加密器 - 使用标准Android加密库
            val cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING")
            cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, ivParameterSpec)

            // 执行加密
            val encrypted = cipher.doFinal(data.toByteArray(Charsets.UTF_8))

            // 使用Base64编码
            return Base64.encodeToString(encrypted, Base64.NO_WRAP)
        } catch (e: Exception) {
            e.printStackTrace()
            return ""
        }
    }

    /**
     * 加密方法重载 - 使用设备ID作为密钥和IV
     * @param data 待加密的数据
     * @param deviceId 设备ID作为密钥
     * @return 加密后的Base64字符串
     */
    fun encrypt(data: String, deviceId: String): String {
        val key = deviceId.padEnd(32, '0') // 确保密钥长度为32字节
        val iv = deviceId.take(16).padEnd(16, '0') // 确保IV长度为16字节
        return encrypt(data, key, iv)
    }
    /**
     * 解密方法
     * @param encryptedData 加密后的Base64字符串
     * @param key 加密密钥
     * @param iv 初始化向量
     * @return 解密后的字符串
     */
    fun decrypt(encryptedData: String, key: String, iv: String): String {
        try {
            // 创建初始化向量
            val ivParameterSpec = IvParameterSpec(iv.toByteArray(Charsets.UTF_8))
            
            // 创建密钥
            val secretKeySpec = SecretKeySpec(key.toByteArray(Charsets.UTF_8), "AES")
            
            // 初始化解密器
            val cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING")
            cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, ivParameterSpec)
            
            // 解码Base64
            val decodedData = Base64.decode(encryptedData, Base64.NO_WRAP)
            
            // 执行解密
            val decrypted = cipher.doFinal(decodedData)
            
            return String(decrypted, Charsets.UTF_8)
        } catch (e: Exception) {
            e.printStackTrace()
            return ""
        }
    }

    /**
     * 解密方法重载 - 使用设备ID作为密钥和IV
     * @param encryptedData 加密后的Base64字符串
     * @param deviceId 设备ID作为密钥
     * @return 解密后的字符串
     */
    fun decrypt(encryptedData: String, deviceId: String): String {
        val key = deviceId.padEnd(32, '0') // 确保密钥长度为32字节
        val iv = deviceId.take(16).padEnd(16, '0') // 确保IV长度为16字节
        return decrypt(encryptedData, key, iv)
    }

    /**
     * 将十六进制字符串转换为byte[]
     */
    private fun hexStr2Bytes(hexStr: String): ByteArray {
        val hexStr = hexStr.trim().replace(" ", "").uppercase()
        val len = hexStr.length / 2
        val result = ByteArray(len)
        
        for (i in 0 until len) {
            val highByte = hexStr[i * 2].toString().toInt(16) shl 4
            val lowByte = hexStr[i * 2 + 1].toString().toInt(16)
            result[i] = (highByte or lowByte).toByte()
        }
        
        return result
    }

    /**
     * 将byte[]转换为十六进制字符串
     */
    private fun byte2HexStr(bytes: ByteArray): String {
        val sb = StringBuilder()
        for (b in bytes) {
            val hex = Integer.toHexString(b.toInt() and 0xFF)
            if (hex.length == 1) {
                sb.append('0')
            }
            sb.append(hex)
        }
        return sb.toString()
    }
} 