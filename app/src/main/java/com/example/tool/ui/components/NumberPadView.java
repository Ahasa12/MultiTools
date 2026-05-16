package com.example.tool.ui.components;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.Button;
import android.widget.GridLayout;
import androidx.annotation.Nullable;
import com.example.multitool.R;

public class NumberPadView extends GridLayout {
    
    private OnNumberPadListener listener;
    
    public interface OnNumberPadListener {
        void onNumberClick(String number);
        void onDeleteClick();
        void onClearClick();
        void onEnterClick();
    }
    
    public NumberPadView(Context context) {
        super(context);
        init(context);
    }
    
    public NumberPadView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }
    
    public NumberPadView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }
    
    private void init(Context context) {
        setColumnCount(3);
        setRowCount(4);
        
        LayoutInflater.from(context).inflate(R.layout.component_number_pad, this, true);
        
        // Setup number buttons
        int[] numberIds = {R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                          R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9};
        
        for (int id : numberIds) {
            Button btn = findViewById(id);
            btn.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onNumberClick(btn.getText().toString());
                }
            });
        }
        
        // Setup control buttons
        Button btnDot = findViewById(R.id.btnDot);
        btnDot.setOnClickListener(v -> {
            if (listener != null) listener.onNumberClick(".");
        });
        
        Button btnDelete = findViewById(R.id.btnDelete);
        btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteClick();
        });
        
        Button btnClear = findViewById(R.id.btnClear);
        btnClear.setOnClickListener(v -> {
            if (listener != null) listener.onClearClick();
        });
        
        Button btnEnter = findViewById(R.id.btnEnter);
        btnEnter.setOnClickListener(v -> {
            if (listener != null) listener.onEnterClick();
        });
    }
    
    public void setOnNumberPadListener(OnNumberPadListener listener) {
        this.listener = listener;
    }
}








