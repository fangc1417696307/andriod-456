package cn.edu.sicnu.cardgame.data

import android.content.Context
import cn.edu.sicnu.cardgame.R
import cn.edu.sicnu.cardgame.model.Gender
import cn.edu.sicnu.cardgame.model.Player
import java.io.ObjectInputStream
import java.io.ObjectOutputStream

/**
 * 玩家信息仓库（单例），实验六改为"内存 + 文件"双份：
 *
 *  - 启动时 [init] 先尝试用 [ObjectInputStream] 从 `openFileInput("player.dat")` 读回上次保存的
 *    [Player]，读不到（第一次运行、文件损坏）时才用 strings.xml 里的默认值；
 *  - 用户点"保存"、或者游戏刷新了最高分时调用 [save]，用 [ObjectOutputStream] 把整个对象
 *    写到 `openFileOutput("player.dat")`。
 *
 * 为了让实验四、实验五的代码不用大改，这里保留了 name、highScore 等属性，
 * 它们都直接转发到 [player] 上。
 */
object PlayerStore {

    /** 存档文件名，写在应用私有目录里（data/data/包名/files/player.dat） */
    const val FILE_NAME = "player.dat"

    private lateinit var appContext: Context

    lateinit var player: Player
        private set

    /** 应用启动时调用：优先读存档，读不到就用默认值 */
    fun init(context: Context) {
        appContext = context.applicationContext
        player = readPlayer() ?: defaultPlayer()
    }

    /** 把当前玩家信息写回文件 */
    fun save() {
        if (!::player.isInitialized) {
            return
        }
        try {
            appContext.openFileOutput(FILE_NAME, Context.MODE_PRIVATE).use { output ->
                ObjectOutputStream(output).use { stream ->
                    stream.writeObject(player)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /** 还原为默认数据并覆盖存档，供单元测试/UI 测试使用 */
    fun reset(context: Context) {
        appContext = context.applicationContext
        player = defaultPlayer()
        save()
    }

    /** 用资源文件中的默认（示例）数据构造一个 Player */
    private fun defaultPlayer(): Player {
        val resources = appContext.resources
        return Player(
            name = resources.getString(R.string.default_name),
            studentId = resources.getString(R.string.default_student_id),
            phone = resources.getString(R.string.default_phone),
            email = resources.getString(R.string.default_email),
            hobbies = linkedSetOf(
                resources.getString(R.string.hobby_travel),
                resources.getString(R.string.hobby_reading)
            )
        )
    }

    /** 从文件中读回 Player；文件不存在或反序列化失败时返回 null */
    private fun readPlayer(): Player? {
        return try {
            appContext.openFileInput(FILE_NAME).use { input ->
                ObjectInputStream(input).use { stream ->
                    stream.readObject() as Player
                }
            }
        } catch (e: Exception) {
            null
        }
    }

    // ---------------- 以下属性只是 player 的快捷访问方式 ----------------

    var name: String
        get() = player.name
        set(value) {
            player.name = value
        }

    var studentId: String
        get() = player.studentId
        set(value) {
            player.studentId = value
        }

    var gender: Gender
        get() = player.gender
        set(value) {
            player.gender = value
        }

    var phone: String
        get() = player.phone
        set(value) {
            player.phone = value
        }

    var email: String
        get() = player.email
        set(value) {
            player.email = value
        }

    var hobbies: Set<String>
        get() = player.hobbies
        set(value) {
            player.hobbies = value
        }

    var avatarRes: Int
        get() = player.avatarRes
        set(value) {
            player.avatarRes = value
        }

    var highScore: Int
        get() = player.highScore
        set(value) {
            player.highScore = value
        }
}
