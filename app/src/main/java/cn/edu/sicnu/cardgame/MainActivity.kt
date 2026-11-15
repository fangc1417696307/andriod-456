package cn.edu.sicnu.cardgame

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import cn.edu.sicnu.cardgame.data.PlayerStore
import cn.edu.sicnu.cardgame.fragment.PairGameFragment
import cn.edu.sicnu.cardgame.fragment.PersonalInfoFragment
import cn.edu.sicnu.cardgame.fragment.TripleGameFragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/**
 * 主界面：实验六改为"一个 Activity + 三个 Fragment"的结构。
 *
 * [R.id.fragmentContainer] 是 FragmentContainerView，底部 [R.id.bottomNav] 是
 * BottomNavigationView，点击不同 Tab 时把对应的 Fragment replace 进容器：
 *  - 个人信息 → [PersonalInfoFragment]
 *  - 两张牌   → [PairGameFragment]
 *  - 三张牌   → [TripleGameFragment]
 *
 * 实验五的"关于"菜单仍然保留在 ActionBar 上。
 */
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_info -> showFragment(PersonalInfoFragment())
                R.id.nav_pair -> showFragment(PairGameFragment())
                R.id.nav_triple -> showFragment(TripleGameFragment())
            }
            true
        }
        // 只有第一次创建时才手动选中"个人信息"，重建时交给 FragmentManager 恢复
        if (savedInstanceState == null) {
            bottomNav.selectedItemId = R.id.nav_info
        }
    }

    /** 把 Fragment 放进容器；replace 会先让旧 Fragment 走 onStop，从而把局面写进文件 */
    private fun showFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    /** 加载菜单资源（res/menu/menu_main.xml） */
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    /** 点击"关于"菜单项时弹出对话框 */
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_about -> {
                showAboutDialog()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    /**
     * 关于对话框：内容来自 dialog_about.xml，标题、版本、作者等文字全部取自字符串资源，
     * 作者与学号直接读取当前玩家信息，改完个人信息后对话框也会跟着变。
     */
    private fun showAboutDialog() {
        val content = layoutInflater.inflate(R.layout.dialog_about, null)
        content.findViewById<TextView>(R.id.tvAboutVersion).text =
            getString(R.string.about_version, getString(R.string.app_version))
        content.findViewById<TextView>(R.id.tvAboutAuthor).text =
            getString(R.string.about_author, PlayerStore.name)
        content.findViewById<TextView>(R.id.tvAboutStudentId).text =
            getString(R.string.about_student_id, PlayerStore.studentId)

        MaterialAlertDialogBuilder(this)
            .setView(content)
            .setPositiveButton(R.string.action_ok, null)
            .show()
    }
}
