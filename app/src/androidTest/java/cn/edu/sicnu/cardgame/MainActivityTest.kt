package cn.edu.sicnu.cardgame

import android.content.Context
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withContentDescription
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import cn.edu.sicnu.cardgame.data.PlayerStore
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * 主界面的 UI 测试（Espresso）：
 * 校验默认显示的个人信息 Fragment、二级界面跳转、
 * 底部导航切换三个 Fragment，以及"关于"菜单弹出的对话框。
 */
@RunWith(AndroidJUnit4::class)
class MainActivityTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Before
    fun setUp() {
        PlayerStore.reset(context)
        context.deleteFile("game_two.dat")
        context.deleteFile("game_three.dat")
    }

    @Test
    fun showsPersonalInfoFragmentOnStart() {
        ActivityScenario.launch(MainActivity::class.java)

        onView(withId(R.id.tvName)).check(matches(withText(PlayerStore.name)))
        onView(withId(R.id.tvStudentId)).check(matches(withText(PlayerStore.studentId)))
        onView(withId(R.id.tvGender))
            .check(matches(withText(context.getString(R.string.gender_male))))
        onView(withId(R.id.tvPhone)).check(matches(withText(PlayerStore.phone)))
        onView(withId(R.id.tvEmail)).check(matches(withText(PlayerStore.email)))
        onView(withId(R.id.tvHighScore))
            .check(matches(withText(context.getString(R.string.score_format, 0))))
        onView(withId(R.id.btnEditInfo)).check(matches(isDisplayed()))
        onView(withId(R.id.bottomNav)).check(matches(isDisplayed()))
    }

    @Test
    fun clickEditInfo_opensInformationActivity() {
        ActivityScenario.launch(MainActivity::class.java)

        onView(withId(R.id.btnEditInfo)).perform(scrollTo(), click())

        onView(withId(R.id.etName)).check(matches(isDisplayed()))
        onView(withId(R.id.btnSave)).check(matches(isDisplayed()))
    }

    @Test
    fun clickPairTab_showsSixteenCards() {
        ActivityScenario.launch(MainActivity::class.java)

        onView(withContentDescription(R.string.tab_pair)).perform(click())

        onView(withId(R.id.rvCards)).check(matches(withItemCount(16)))
        onView(withId(R.id.tvScore))
            .check(matches(withText(context.getString(R.string.score_format, 0))))
        onView(withId(R.id.tvMode))
            .check(matches(withText(context.getString(R.string.mode_format, 2))))
    }

    @Test
    fun clickTripleTab_showsTwentyFourCards() {
        ActivityScenario.launch(MainActivity::class.java)

        onView(withContentDescription(R.string.tab_triple)).perform(click())

        onView(withId(R.id.rvCards)).check(matches(withItemCount(24)))
        onView(withId(R.id.tvMode))
            .check(matches(withText(context.getString(R.string.mode_format, 3))))
    }

    @Test
    fun clickAboutMenu_showsAboutDialog() {
        ActivityScenario.launch(MainActivity::class.java)

        onView(withText(R.string.menu_about)).perform(click())

        onView(withId(R.id.tvAboutVersion)).check(
            matches(withText(context.getString(R.string.about_version, context.getString(R.string.app_version))))
        )
        onView(withId(R.id.tvAboutAuthor)).check(
            matches(withText(context.getString(R.string.about_author, PlayerStore.name)))
        )
        onView(withId(R.id.tvAboutStudentId)).check(
            matches(withText(context.getString(R.string.about_student_id, PlayerStore.studentId)))
        )

        onView(withText(R.string.action_ok)).perform(click())
    }
}
