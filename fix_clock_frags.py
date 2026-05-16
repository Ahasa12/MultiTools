import os

def write(path, content):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(content)

base = "app/src/main/java/com/example/tool/tools/clock/"

write(base + "StopwatchFragment.java", """package com.example.tool.tools.clock;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
public class StopwatchFragment extends Fragment {
    @Override public View onCreateView(LayoutInflater i, ViewGroup c, Bundle b) {
        return new View(getContext());
    }
}
""")

write(base + "TimerFragment.java", """package com.example.tool.tools.clock;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
public class TimerFragment extends Fragment {
    @Override public View onCreateView(LayoutInflater i, ViewGroup c, Bundle b) {
        return new View(getContext());
    }
}
""")

write(base + "WorldClockFragment.java", """package com.example.tool.tools.clock;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
public class WorldClockFragment extends Fragment {
    @Override public View onCreateView(LayoutInflater i, ViewGroup c, Bundle b) {
        return new View(getContext());
    }
}
""")

write(base + "AlarmFragment.java", """package com.example.tool.tools.clock;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
public class AlarmFragment extends Fragment {
    @Override public View onCreateView(LayoutInflater i, ViewGroup c, Bundle b) {
        return new View(getContext());
    }
}
""")

print("Done")
