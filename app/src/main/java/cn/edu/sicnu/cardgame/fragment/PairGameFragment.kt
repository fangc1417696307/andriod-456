package cn.edu.sicnu.cardgame.fragment

/**
 * 两张牌的翻牌游戏：16 张牌，凑够两张点数（或花色）相同即配对。
 * 局面保存在 game_two.dat 里。
 */
class PairGameFragment : GameFragment() {

    override val matchCount: Int = 2
    override val cardCount: Int = 16
    override val stateFileName: String = "game_two.dat"
    override val portraitColumns: Int = 4
    override val landscapeColumns: Int = 8
}
