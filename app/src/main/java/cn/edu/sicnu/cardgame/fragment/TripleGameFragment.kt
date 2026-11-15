package cn.edu.sicnu.cardgame.fragment

/**
 * 三张牌的翻牌游戏：24 张牌，三张点数全同（或花色全同）才配对。
 * 局面保存在 game_three.dat 里。
 */
class TripleGameFragment : GameFragment() {

    override val matchCount: Int = 3
    override val cardCount: Int = 24
    override val stateFileName: String = "game_three.dat"
    override val portraitColumns: Int = 4
    override val landscapeColumns: Int = 6
}
