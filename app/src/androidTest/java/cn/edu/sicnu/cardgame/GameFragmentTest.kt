package cn.edu.sicnu.cardgame

import android.content.Context
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withContentDescription
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import cn.edu.sicnu.cardgame.data.PlayerStore
import cn.edu.sicnu.cardgame.fragment.GameFragment
import cn.edu.sicnu.cardgame.model.CardMatchingGame
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * 翻牌游戏 Fragment 的 UI 测试（Espresso）：
 * 两个玩法各自的牌数、翻牌扣分、三张牌配对、重新开始，
 * 以及"切走再切回来"能从文件里恢复同一局（序列化存档）。
 */
@RunWith(AndroidJUnit4::class)
class GameFragmentTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun scoreText(score: Int): String = context.getString(R.string.score_format, score)

    private fun groupsText(matched: Int, total: Int): String =
        context.getString(R.string.groups_format, matched, total)

    @Before
    fun setUp() {
        PlayerStore.reset(context)
        context.deleteFile("game_two.dat")
        context.deleteFile("game_three.dat")
    }

    private fun openTripleGame(): ActivityScenario<MainActivity> {
        val scenario = ActivityScenario.launch(MainActivity::class.java)
        onView(withContentDescription(R.string.tab_triple)).perform(click())
        onView(withId(R.id.rvCards)).check(matches(isDisplayed()))
        return scenario
    }

    private fun gameOf(scenario: ActivityScenario<MainActivity>): CardMatchingGame {
        var game: CardMatchingGame? = null
        scenario.onActivity { activity ->
            val fragment = activity.supportFragmentManager
                .findFragmentById(R.id.fragmentContainer) as GameFragment
            game = fragment.controller.model
        }
        return requireNotNull(game)
    }

    @Test
    fun tripleGame_dealsTwentyFourFaceDownCards() {
        ActivityScenario.launch(MainActivity::class.java)

        onView(withContentDescription(R.string.tab_triple)).perform(click())

        onView(withId(R.id.rvCards)).check(matches(withItemCount(24)))
        onView(withId(R.id.tvScore)).check(matches(withText(scoreText(0))))
        onView(withId(R.id.tvGroups)).check(matches(withText(groupsText(0, 8))))
        onView(withCardIndex(0, faceUp = false)).check(matches(isDisplayed()))
    }

    @Test
    fun pairGame_dealsSixteenFaceDownCards() {
        ActivityScenario.launch(MainActivity::class.java)

        onView(withContentDescription(R.string.tab_pair)).perform(click())

        onView(withId(R.id.rvCards)).check(matches(withItemCount(16)))
        onView(withId(R.id.tvGroups)).check(matches(withText(groupsText(0, 8))))
    }

    @Test
    fun clickCard_turnsItFaceUpAndCostsOnePoint() {
        openTripleGame()

        onView(withCardIndex(0)).perform(click())

        onView(withId(R.id.tvScore)).check(matches(withText(scoreText(-1))))
        onView(withCardIndex(0, faceUp = true)).check(matches(isDisplayed()))
    }

    @Test
    fun clickSameCardTwice_turnsItBackWithoutChangingScore() {
        openTripleGame()

        onView(withCardIndex(3)).perform(click())
        onView(withCardIndex(3)).perform(click())

        onView(withId(R.id.tvScore)).check(matches(withText(scoreText(-1))))
        onView(withCardIndex(3, faceUp = false)).check(matches(isDisplayed()))
    }

    @Test
    fun clickThreeCardsOfSameRank_marksThemMatchedAndScoresBonus() {
        val scenario = openTripleGame()
        val triple = gameOf(scenario).cards
            .withIndex()
            .groupBy { it.value.rankName }
            .values
            .first { it.size == 3 }
            .map { it.index }
        assertEquals(3, triple.size)

        triple.forEach { onView(withCardIndex(it)).perform(click()) }

        // -1 -1 + 4 * 4 -1 = 13
        onView(withId(R.id.tvScore)).check(matches(withText(scoreText(13))))
        onView(withId(R.id.tvGroups)).check(matches(withText(groupsText(1, 8))))
    }

    @Test
    fun clickRestart_resetsScoreAndHidesAllCards() {
        openTripleGame()
        onView(withCardIndex(0)).perform(click())
        onView(withId(R.id.tvScore)).check(matches(withText(scoreText(-1))))

        onView(withId(R.id.btnRestart)).perform(click())

        onView(withId(R.id.tvScore)).check(matches(withText(scoreText(0))))
        onView(withCardIndex(0, faceUp = false)).check(matches(isDisplayed()))
    }

    @Test
    fun switchTabAndBack_restoresTheSameGameFromFile() {
        ActivityScenario.launch(MainActivity::class.java)
        onView(withContentDescription(R.string.tab_triple)).perform(click())
        onView(withCardIndex(0)).perform(click())
        onView(withCardIndex(1)).perform(click())
        onView(withId(R.id.tvScore)).check(matches(withText(scoreText(-2))))

        // 切到个人信息 Tab：游戏 Fragment 走 onStop，局面被写进 game_three.dat
        onView(withContentDescription(R.string.tab_info)).perform(click())
        onView(withId(R.id.tvName)).check(matches(isDisplayed()))
        // 再切回来：新的 Fragment 从文件里把同一局读出来
        onView(withContentDescription(R.string.tab_triple)).perform(click())

        onView(withId(R.id.tvScore)).check(matches(withText(scoreText(-2))))
        onView(withCardIndex(0, faceUp = true)).check(matches(isDisplayed()))
        onView(withCardIndex(1, faceUp = true)).check(matches(isDisplayed()))
    }
}
