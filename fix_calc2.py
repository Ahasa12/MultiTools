content = """<?xml version="1.0" encoding="utf-8"?>
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="#1a1a2e">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="4dp">

        <!-- Display -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:background="#0f3460"
            android:padding="8dp"
            android:layout_marginBottom="4dp">

            <TextView
                android:id="@+id/historyDisplay"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:textSize="14sp"
                android:gravity="end"
                android:textColor="#aaaaaa"
                android:minHeight="24dp"
                android:text=""/>

            <TextView
                android:id="@+id/display"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:textSize="36sp"
                android:gravity="end"
                android:textColor="#ffffff"
                android:text="0"
                android:minHeight="60dp"
                android:paddingTop="4dp"/>
        </LinearLayout>

        <!-- Row 1: SHIFT ALPHA MODE ON -->
        <LinearLayout android:layout_width="match_parent" android:layout_height="48dp" android:orientation="horizontal" android:layout_marginBottom="2dp">
            <Button android:id="@+id/btn_shift" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="SHIFT" android:textSize="9sp" android:backgroundTint="#e4a11b" android:textColor="#000000" android:layout_margin="1dp"/>
            <Button android:id="@+id/btn_alpha" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="ALPHA" android:textSize="9sp" android:backgroundTint="#c62a2a" android:textColor="#ffffff" android:layout_margin="1dp"/>
            <Button android:id="@+id/btn_mode" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="MODE" android:textSize="9sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
            <Button android:id="@+id/btn_on" android:layout_width="0dp" android.layout_height="match_parent" android:layout_weight="1" android:text="ON" android:textSize="9sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
        </LinearLayout>

        <!-- Row 2: CALC CMPLX STAT BASE -->
        <LinearLayout android:layout_width="match_parent" android:layout_height="48dp" android:orientation="horizontal" android:layout_marginBottom="2dp">
            <Button android:id="@+id/btn_calc" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="CALC" android:textSize="9sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
            <Button android:id="@+id/btn_integral" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="?dx" android:textSize="9sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
            <Button android:id="@+id/btn_derivative" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="d/dx" android:textSize="9sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
            <Button android:id="@+id/btn_sum" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="?" android:textSize="9sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
        </LinearLayout>

        <!-- Row 3: sin cos tan -->
        <LinearLayout android:layout_width="match_parent" android:layout_height="48dp" android:orientation="horizontal" android:layout_marginBottom="2dp">
            <Button android:id="@+id/btn_sin" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="sin" android:textSize="11sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
            <Button android:id="@+id/btn_cos" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="cos" android:textSize="11sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
            <Button android:id="@+id/btn_tan" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="tan" android:textSize="11sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
            <Button android:id="@+id/btn_log" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="log" android:textSize="11sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
            <Button android:id="@+id/btn_ln" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="ln" android:textSize="11sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
        </LinearLayout>

        <!-- Row 4: x^y sqrt cbrt xroot -->
        <LinearLayout android:layout_width="match_parent" android:layout_height="48dp" android:orientation="horizontal" android:layout_marginBottom="2dp">
            <Button android:id="@+id/btn_pow" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="x^y" android:textSize="11sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
            <Button android:id="@+id/btn_sqrt" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="?" android:textSize="11sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
            <Button android:id="@+id/btn_square" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="x?" android:textSize="11sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
            <Button android:id="@+id/btn_inverse" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="x??" android:textSize="11sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
            <Button android:id="@+id/btn_abs" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="|x|" android:textSize="11sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
        </LinearLayout>

        <!-- Row 5: ( ) , % DEL -->
        <LinearLayout android:layout_width="match_parent" android:layout_height="48dp" android:orientation="horizontal" android:layout_marginBottom="2dp">
            <Button android:id="@+id/btn_open_paren" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="(" android:textSize="16sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
            <Button android:id="@+id/btn_close_paren" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text=")" android:textSize="16sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
            <Button android:id="@+id/btn_percent" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="%" android:textSize="16sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
            <Button android:id="@+id/btn_clear_entry" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="CE" android:textSize="11sp" android:backgroundTint="#8b0000" android:textColor="#ffffff" android:layout_margin="1dp"/>
            <Button android:id="@+id/btn_backspace" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="?" android:textSize="16sp" android:backgroundTint="#8b0000" android:textColor="#ffffff" android:layout_margin="1dp"/>
        </LinearLayout>

        <!-- Row 6: M+ M- MR MC C -->
        <LinearLayout android:layout_width="match_parent" android:layout_height="48dp" android:orientation="horizontal" android:layout_marginBottom="2dp">
            <Button android:id="@+id/btn_m_plus" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="M+" android:textSize="11sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
            <Button android:id="@+id/btn_m_minus" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="M-" android:textSize="11sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
            <Button android:id="@+id/btn_mr" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="MR" android:textSize="11sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
            <Button android:id="@+id/btn_mc" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="MC" android:textSize="11sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
            <Button android:id="@+id/btn_clear" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="AC" android:textSize="11sp" android:backgroundTint="#8b0000" android:textColor="#ffffff" android:layout_margin="1dp"/>
        </LinearLayout>

        <!-- Row 7: 7 8 9 / sign -->
        <LinearLayout android:layout_width="match_parent" android:layout_height="56dp" android:orientation="horizontal" android:layout_marginBottom="2dp">
            <Button android:id="@+id/btn_7" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="7" android:textSize="20sp" android:backgroundTint="#16213e" android:textColor="#ffffff" android:layout_margin="1dp" android:tag="7"/>
            <Button android:id="@+id/btn_8" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="8" android:textSize="20sp" android:backgroundTint="#16213e" android:textColor="#ffffff" android:layout_margin="1dp" android:tag="8"/>
            <Button android:id="@+id/btn_9" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="9" android:textSize="20sp" android:backgroundTint="#16213e" android:textColor="#ffffff" android:layout_margin="1dp" android:tag="9"/>
            <Button android:id="@+id/btn_divide" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="?" android:textSize="20sp" android:backgroundTint="#e4a11b" android:textColor="#000000" android:layout_margin="1dp"/>
            <Button android:id="@+id/btn_sign" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="+/-" android:textSize="14sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
        </LinearLayout>

        <!-- Row 8: 4 5 6 * ms -->
        <LinearLayout android:layout_width="match_parent" android:layout_height="56dp" android:orientation="horizontal" android:layout_marginBottom="2dp">
            <Button android:id="@+id/btn_4" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="4" android:textSize="20sp" android:backgroundTint="#16213e" android:textColor="#ffffff" android:layout_margin="1dp" android:tag="4"/>
            <Button android:id="@+id/btn_5" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="5" android:textSize="20sp" android:backgroundTint="#16213e" android:textColor="#ffffff" android:layout_margin="1dp" android:tag="5"/>
            <Button android:id="@+id/btn_6" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="6" android:textSize="20sp" android:backgroundTint="#16213e" android:textColor="#ffffff" android:layout_margin="1dp" android:tag="6"/>
            <Button android:id="@+id/btn_multiply" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="?" android:textSize="20sp" android:backgroundTint="#e4a11b" android:textColor="#000000" android:layout_margin="1dp"/>
            <Button android:id="@+id/btn_ms" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="MS" android:textSize="14sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
        </LinearLayout>

        <!-- Row 9: 1 2 3 - pi -->
        <LinearLayout android:layout_width="match_parent" android:layout_height="56dp" android:orientation="horizontal" android:layout_marginBottom="2dp">
            <Button android:id="@+id/btn_1" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="1" android:textSize="20sp" android:backgroundTint="#16213e" android:textColor="#ffffff" android:layout_margin="1dp" android:tag="1"/>
            <Button android:id="@+id/btn_2" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="2" android:textSize="20sp" android:backgroundTint="#16213e" android:textColor="#ffffff" android:layout_margin="1dp" android:tag="2"/>
            <Button android:id="@+id/btn_3" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="3" android:textSize="20sp" android:backgroundTint="#16213e" android:textColor="#ffffff" android:layout_margin="1dp" android:tag="3"/>
            <Button android:id="@+id/btn_subtract" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="-" android:textSize="20sp" android:backgroundTint="#e4a11b" android:textColor="#000000" android:layout_margin="1dp"/>
            <Button android:id="@+id/btn_pi" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="?" android:textSize="20sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
        </LinearLayout>

        <!-- Row 10: 0 . ans = + -->
        <LinearLayout android:layout_width="match_parent" android:layout_height="56dp" android:orientation="horizontal" android:layout_marginBottom="2dp">
            <Button android:id="@+id/btn_0" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="0" android:textSize="20sp" android:backgroundTint="#16213e" android:textColor="#ffffff" android:layout_margin="1dp" android:tag="0"/>
            <Button android:id="@+id/btn_dot" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="." android:textSize="20sp" android:backgroundTint="#16213e" android:textColor="#ffffff" android:layout_margin="1dp" android:tag="."/>
            <Button android:id="@+id/btn_ans" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="ANS" android:textSize="12sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
            <Button android:id="@+id/btn_equals" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="=" android:textSize="20sp" android:backgroundTint="#c62a2a" android:textColor="#ffffff" android:layout_margin="1dp"/>
            <Button android:id="@+id/btn_add" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="+" android:textSize="20sp" android:backgroundTint="#e4a11b" android:textColor="#000000" android:layout_margin="1dp"/>
        </LinearLayout>

    </LinearLayout>
</ScrollView>
"""
with open("app/src/main/res/layout/activity_calculator.xml", "w", encoding="utf-8") as f:
    f.write(content)
print("Done")
