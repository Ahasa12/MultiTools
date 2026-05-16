package com.example.tool.ui.components;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.Nullable;
import com.example.multitool.R;

public class CustomToolbar extends LinearLayout {
    
    private ImageButton btnBack, btnMenu;
    private TextView txtTitle;
    private OnToolbarActionListener listener;
    
    public interface OnToolbarActionListener {
        void onBackClick();
        void onMenuClick();
    }
    
    public CustomToolbar(Context context) {
        super(context);
        init(context, null);
    }
    
    public CustomToolbar(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context, attrs);
    }
    
    public CustomToolbar(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context, attrs);
    }
    
    private void init(Context context, AttributeSet attrs) {
        LayoutInflater.from(context).inflate(R.layout.component_custom_toolbar, this, true);
        
        btnBack = findViewById(R.id.btnBack);
        btnMenu = findViewById(R.id.btnMenu);
        txtTitle = findViewById(R.id.txtTitle);
        
        btnBack.setOnClickListener(v -> {
            if (listener != null) {
                listener.onBackClick();
            }
        });
        
        btnMenu.setOnClickListener(v -> {
            if (listener != null) {
                listener.onMenuClick();
            }
        });
        
        if (attrs != null) {
            TypedArray a = context.getTheme().obtainStyledAttributes(attrs, R.styleable.CustomToolbar, 0, 0);
            
            try {
                String title = a.getString(R.styleable.CustomToolbar_toolbarTitle);
                if (title != null) {
                    setTitle(title);
                }
                
                boolean showBack = a.getBoolean(R.styleable.CustomToolbar_showBackButton, true);
                boolean showMenu = a.getBoolean(R.styleable.CustomToolbar_showMenuButton, false);
                
                btnBack.setVisibility(showBack ? VISIBLE : GONE);
                btnMenu.setVisibility(showMenu ? VISIBLE : GONE);
                
            } finally {
                a.recycle();
            }
        }
    }
    
    public void setTitle(String title) {
        txtTitle.setText(title);
    }
    
    public void setOnToolbarActionListener(OnToolbarActionListener listener) {
        this.listener = listener;
    }
    
    public void setBackButtonVisible(boolean visible) {
        btnBack.setVisibility(visible ? VISIBLE : GONE);
    }
    
    public void setMenuButtonVisible(boolean visible) {
        btnMenu.setVisibility(visible ? VISIBLE : GONE);
    }
}








