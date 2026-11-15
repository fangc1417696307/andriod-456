package cn.edu.sicnu.cardgame.fragment

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import cn.edu.sicnu.cardgame.PersonInformationActivity
import cn.edu.sicnu.cardgame.R
import cn.edu.sicnu.cardgame.data.PlayerStore
import cn.edu.sicnu.cardgame.model.Gender
import com.google.android.material.button.MaterialButton
import com.google.android.material.imageview.ShapeableImageView

/**
 * 个人信息 Fragment（第 1 个 Fragment）。
 *
 * 只负责"显示"：玩家数据来自 [PlayerStore]，它启动时从 player.dat 反序列化，
 * 所以退出程序再打开，姓名、爱好、最高分都还在。
 * 点"修改个人信息"仍然打开 [PersonInformationActivity]，返回本界面时在 onResume 里重新读取，
 * 保证改完的信息立刻生效。
 */
class PersonalInfoFragment : Fragment(R.layout.fragment_personal_info) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<MaterialButton>(R.id.btnEditInfo).setOnClickListener {
            startActivity(Intent(requireContext(), PersonInformationActivity::class.java))
        }
    }

    /** 从修改界面返回、或从其它 Tab 切回来时刷新一次 */
    override fun onResume() {
        super.onResume()
        bindPlayer()
    }

    private fun bindPlayer() {
        val view = view ?: return
        view.findViewById<ShapeableImageView>(R.id.ivAvatar).setImageResource(PlayerStore.avatarRes)
        view.findViewById<TextView>(R.id.tvName).text = PlayerStore.name
        view.findViewById<TextView>(R.id.tvStudentId).text = PlayerStore.studentId
        view.findViewById<TextView>(R.id.tvGender).text = getString(
            if (PlayerStore.gender == Gender.MALE) {
                R.string.gender_male
            } else {
                R.string.gender_female
            }
        )
        view.findViewById<TextView>(R.id.tvPhone).text = PlayerStore.phone
        view.findViewById<TextView>(R.id.tvEmail).text = PlayerStore.email
        view.findViewById<TextView>(R.id.tvHobby).text = hobbiesText()
        view.findViewById<TextView>(R.id.tvHighScore).text =
            getString(R.string.score_format, PlayerStore.highScore)
    }

    private fun hobbiesText(): String {
        if (PlayerStore.hobbies.isEmpty()) {
            return getString(R.string.empty_value)
        }
        return PlayerStore.hobbies.joinToString(getString(R.string.hobby_separator))
    }
}
