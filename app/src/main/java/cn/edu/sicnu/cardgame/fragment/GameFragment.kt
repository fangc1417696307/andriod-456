package cn.edu.sicnu.cardgame.fragment

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.annotation.VisibleForTesting
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import cn.edu.sicnu.cardgame.R
import cn.edu.sicnu.cardgame.controller.CardGameController
import cn.edu.sicnu.cardgame.data.PlayerStore
import cn.edu.sicnu.cardgame.model.CardMatchingGame
import cn.edu.sicnu.cardgame.view.CardAdapter
import com.google.android.material.button.MaterialButton
import java.io.ObjectInputStream
import java.io.ObjectOutputStream

/**
 * 翻牌游戏 Fragment 的公共实现（Controller 层）。
 *
 * 实验六把实验五的 CardGameActivity 拆成 Fragment：界面（fragment_game.xml）、
 * 适配器（[CardAdapter]）与模型（[CardMatchingGame]）都不变，只是"宿主"从 Activity 换成 Fragment。
 *
 * 两个玩法共用这一个 Fragment，区别只在三个抽象属性：判定张数、牌数、存档文件名。
 * 退出程序（或切到别的 Tab）时用 [ObjectOutputStream] 把整个 [CardMatchingGame] 写进
 * `openFileOutput(存档文件名)`，再进来时用 [ObjectInputStream] 读回来，分数和牌面都能继续。
 */
abstract class GameFragment : Fragment(R.layout.fragment_game) {

    /** 每凑够几张牌判定一次：两张牌玩法是 2，三张牌玩法是 3 */
    protected abstract val matchCount: Int

    /** 牌桌上的牌数 */
    protected abstract val cardCount: Int

    /** 存档文件名：两个玩法各存各的，互不覆盖 */
    protected abstract val stateFileName: String

    /** 竖屏 / 横屏的列数 */
    protected abstract val portraitColumns: Int
    protected abstract val landscapeColumns: Int

    /** 游戏控制器：界面上的操作都交给它，UI 测试也通过它读取模型 */
    @VisibleForTesting
    lateinit var controller: CardGameController

    private lateinit var adapter: CardAdapter
    private lateinit var scoreText: TextView
    private lateinit var groupsText: TextView
    private lateinit var bestText: TextView

    /** 按当前屏幕方向选列数：同一个 Fragment 横竖屏都能用 */
    private val columns: Int
        get() = if (resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            landscapeColumns
        } else {
            portraitColumns
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        scoreText = view.findViewById(R.id.tvScore)
        groupsText = view.findViewById(R.id.tvGroups)
        bestText = view.findViewById(R.id.tvBest)
        view.findViewById<TextView>(R.id.tvMode).text = getString(R.string.mode_format, matchCount)

        controller = CardGameController(cardCount, matchCount)
        controller.listener = object : CardGameController.Listener {
            override fun onGameStateChanged(score: Int, matchedGroups: Int, totalGroups: Int) {
                updateUi(score, matchedGroups, totalGroups)
            }
        }

        val rows = (cardCount + columns - 1) / columns
        adapter = CardAdapter(rows) { index ->
            controller.selectCard(index)
            // 每走一步就落盘，即使进程被系统直接杀掉也不会丢局面
            saveGame()
        }
        val recyclerView = view.findViewById<RecyclerView>(R.id.rvCards)
        recyclerView.layoutManager = GridLayoutManager(requireContext(), columns)
        recyclerView.adapter = adapter

        // 有存档就接着上次玩，没有就发一桌新牌
        val saved = loadGame()
        if (saved != null && saved.matchCount == matchCount) {
            controller.restoreGame(saved)
        } else {
            controller.startNewGame()
        }

        view.findViewById<MaterialButton>(R.id.btnRestart).setOnClickListener {
            controller.startNewGame()
            saveGame()
        }
    }

    /** 模型变化后刷新牌桌与三个文本 */
    private fun updateUi(score: Int, matchedGroups: Int, totalGroups: Int) {
        if (score > PlayerStore.highScore) {
            PlayerStore.highScore = score
            PlayerStore.save()
        }
        adapter.submitCards(controller.model.cards)
        scoreText.text = getString(R.string.score_format, score)
        groupsText.text = getString(R.string.groups_format, matchedGroups, totalGroups)
        bestText.text = getString(R.string.msg_high_score, PlayerStore.highScore)
    }

    /** 离开界面时再存一次，保证切 Tab、按 Home 之后局面都是最新的 */
    override fun onStop() {
        super.onStop()
        saveGame()
    }

    private fun saveGame() {
        if (!::controller.isInitialized) {
            return
        }
        val context = context ?: return
        try {
            context.openFileOutput(stateFileName, Context.MODE_PRIVATE).use { output ->
                ObjectOutputStream(output).use { stream ->
                    stream.writeObject(controller.model)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun loadGame(): CardMatchingGame? {
        val context = context ?: return null
        return try {
            context.openFileInput(stateFileName).use { input ->
                ObjectInputStream(input).use { stream ->
                    stream.readObject() as CardMatchingGame
                }
            }
        } catch (e: Exception) {
            // 第一次进入（文件不存在）或存档损坏，都当作没有存档
            null
        }
    }
}
