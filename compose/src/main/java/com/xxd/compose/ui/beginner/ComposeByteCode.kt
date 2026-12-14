package com.xxd.compose.ui.beginner

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp

/**
 *    author : xxd
 *    date   : 2026/9/18
 *    desc   : 研究Compose方法反编译后的代码
 *
 *    对于非inline compose，比较发生在被调用的group中，数据也保存在该子group 的 slot 中
 *
 *    // ComposerImpl.kt 内部的实际逻辑
 * fun changed(value: Any?): Boolean {
 *     // 1. 从当前 SlotReader 指向的位置取旧值
 *     val next = nextSlot()
 *
 *     // 2. 比对新值与旧值是否相等
 *     return if (next != value) {
 *         // 3. 如果不相等（或者首次执行遇到 EMPTY 空槽）：
 *         //    通过 SlotWriter 立即将新的 value 写入当前槽位，覆盖掉旧值！
 *         updateValue(value)
 *         true  // 返回 true：告知调用方入参已变（dirty）
 *     } else {
 *         // 4. 如果值完全相等，什么都不用做（保留旧值），指针后移
 *         false // 返回 false：告知调用方入参未变（clean）
 *     }
 * }
 */

@Composable
fun ComposeByteCode() {
    val name by remember { mutableStateOf("Trump") }
    val age = (1..65).random()
    ComposeByteCodeText(name, age)
}

@Composable
fun ComposeByteCodeText(name: String, age : Int) {
    Text(text = "$name $age", fontSize = 20.sp, color = Color.Red)
}

@Preview
@Composable
fun ComposeByteCodeTest(){
    Surface(modifier = Modifier.fillMaxSize()) {
        ComposeByteCode()
    }
}

/**
 *    public static final void ComposeByteCodeText(@NotNull String name, int age, @Nullable Composer $composer, int $changed) {
 *       Intrinsics.checkNotNullParameter(name, "name");
 *
 *       // 开启了一个新的group,比较发生在此group之后，所以数据保存在子slot中
 *       $composer = $composer.startRestartGroup(2039685042);
 *       ComposerKt.sourceInformation($composer, "C(ComposeByteCodeText)N(name,age)29@818L62:ComposeByteCode.kt#86hoop");
 *       int $dirty = $changed;
 *       if (($changed & 14) == 0) {
 *          // change方法既比较，也更新
 *          $dirty = $changed | ($composer.changed(name) ? 4 : 2);
 *       }
 *
 *       if (($changed & 112) == 0) {
 *          $dirty |= $composer.changed(age) ? 32 : 16;
 *       }
 *
 *       if ($composer.shouldExecute(($dirty & 91) != 18, $dirty & 1)) {
 *          if (ComposerKt.isTraceInProgress()) {
 *             ComposerKt.traceEventStart(2039685042, $dirty, -1, "com.xxd.compose.ui.basic.ComposeByteCodeText (ComposeByteCode.kt:28)");
 *          }
 *
 *          String var5 = name + ' ' + age;
 *          long var6 = TextUnitKt.getSp(20);
 *          long var8 = Color.Companion.getRed-0d7_KjU();
 *          TextKt.Text-Nvy7gAk(var5, (Modifier)null, var8, (TextAutoSize)null, var6, (FontStyle)null, (FontWeight)null, (FontFamily)null, 0L, (TextDecoration)null, (TextAlign)null, 0L, 0, false, 0, 0, (Function1)null, (TextStyle)null, $composer, 24960, 0, 262122);
 *          if (ComposerKt.isTraceInProgress()) {
 *             ComposerKt.traceEventEnd();
 *          }
 *       } else {
 *          $composer.skipToGroupEnd();
 *       }
 *
 *       ScopeUpdateScope var10000 = $composer.endRestartGroup();
 *       if (var10000 != null) {
 *          var10000.updateScope(ComposeByteCodeKt::ComposeByteCodeText$lambda$0);
 *       }
 *
 *    }
 */