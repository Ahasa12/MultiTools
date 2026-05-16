package com.example.tool.tools.notes;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.tool.database.AppDatabase;
import com.example.tool.database.NotesDao;
import com.example.tool.models.Note;

import java.util.ArrayList;
import java.util.List;

public class CollaborationManager {

    private final Context context;
    private final NotesDao notesDao;
    private final SharedPreferences prefs;

    private String currentUserEmail;
    private String currentUserName;
    private boolean isSignedIn;

    public CollaborationManager(Context context) {
        this.context = context;
        this.notesDao = AppDatabase.getInstance(context).notesDao();
        this.prefs = context.getSharedPreferences("collab_prefs", Context.MODE_PRIVATE);
        this.currentUserEmail = prefs.getString("user_email", null);
        this.currentUserName = prefs.getString("user_name", null);
        this.isSignedIn = currentUserEmail != null;
    }

    public void shareNote(int noteId, String userEmail, ShareCallback callback) {
        if (!isSignedIn) {
            callback.onError("User not authenticated");
            return;
        }
        // Local stub — no remote sharing without Firebase
        callback.onError("Cloud sharing requires Firebase setup");
    }

    public void syncNotesWithCloud() {
        // Stub — requires Firebase
    }

    public void pushNoteToCloud(Note note) {
        // Stub — requires Firebase
    }

    public List<SharedNote> getSharedWithMe() {
        return new ArrayList<>();
    }

    public boolean isAuthenticated() {
        return isSignedIn;
    }

    public void signIn(String email, String password, AuthCallback callback) {
        if (email == null || email.isEmpty() || password == null || password.isEmpty()) {
            callback.onError("Email and password required");
            return;
        }
        // Save locally
        currentUserEmail = email;
        isSignedIn = true;
        prefs.edit()
            .putString("user_email", email)
            .apply();
        callback.onSuccess();
    }

    public void signUp(String email, String password, String name, AuthCallback callback) {
        if (email == null || email.isEmpty() || password == null || password.isEmpty()) {
            callback.onError("Email and password required");
            return;
        }
        currentUserEmail = email;
        currentUserName = name;
        isSignedIn = true;
        prefs.edit()
            .putString("user_email", email)
            .putString("user_name", name)
            .apply();
        callback.onSuccess();
    }

    public void signOut() {
        currentUserEmail = null;
        currentUserName = null;
        isSignedIn = false;
        prefs.edit().clear().apply();
    }

    public String getCurrentUserEmail() {
        return currentUserEmail;
    }

    public String getCurrentUserName() {
        return currentUserName;
    }

    // --- Inner classes ---

    public static class CloudNote {
        public int id;
        public String title;
        public String content;
        public long timestamp;
    }

    public static class SharedNote {
        public String shareId;
        public int noteId;
        public String ownerId;
        public String ownerName;
        public String title;
        public String permission;
    }

    public interface ShareCallback {
        void onSuccess();
        void onError(String error);
    }

    public interface AuthCallback {
        void onSuccess();
        void onError(String error);
    }
}









