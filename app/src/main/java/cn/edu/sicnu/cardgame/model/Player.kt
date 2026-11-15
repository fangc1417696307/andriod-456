package cn.edu.sicnu.cardgame.model

import androidx.annotation.DrawableRes
import cn.edu.sicnu.cardgame.R
import java.io.Serializable

/** 性别 */
enum class Gender { MALE, FEMALE }

/**
 * 玩家信息（实验六的持久化对象）。
 *
 * 实现 [Serializable] 后就可以整体写进文件：`ObjectOutputStream.writeObject(player)`，
 * 下次启动再用 `ObjectInputStream.readObject()` 读回来，实现"退出程序再打开数据还在"。
 *
 * 注意：所有字段本身也必须是可序列化的（String / 枚举 / Set / Int 都满足）。
 */
data class Player(
    var name: String = "",
    var studentId: String = "",
    var gender: Gender = Gender.MALE,
    var phone: String = "",
    var email: String = "",
    var hobbies: Set<String> = linkedSetOf(),
    @DrawableRes var avatarRes: Int = R.drawable.avatar_blue,
    var highScore: Int = 0
) : Serializable {

    companion object {
        private const val serialVersionUID = 1L
    }
}
