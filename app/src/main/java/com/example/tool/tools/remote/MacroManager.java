package com.example.tool.tools.remote;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class MacroManager {
    
    private Context context;
    private SharedPreferences prefs;
    private Handler handler;
    private IRBlasterHelper irBlaster;
    private static final String PREFS_NAME = "remote_macros";
    private static final String KEY_MACROS = "macros";
    
    public MacroManager(Context context) {
        this.context = context;
        this.prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        this.handler = new Handler();
        this.irBlaster = new IRBlasterHelper(context);
    }
    
    public void createMacro(String name, List<MacroCommand> commands) {
        Macro macro = new Macro();
        macro.setId(System.currentTimeMillis());
        macro.setName(name);
        macro.setCommands(commands);
        
        List<Macro> macros = getMacros();
        macros.add(macro);
        saveMacros(macros);
    }
    
    public void executeMacro(Macro macro) {
        executeMacro(macro, 0);
    }
    
    private void executeMacro(final Macro macro, final int index) {
        if (index >= macro.getCommands().size()) {
            return;
        }
        
        MacroCommand command = macro.getCommands().get(index);
        
        // Send IR command
        if (command.getType().equals("ir")) {
            irBlaster.sendIRCode(command.getDevice(), command.getCommand());
        }
        
        // Schedule next command
        handler.postDelayed(() -> executeMacro(macro, index + 1), command.getDelay());
    }
    
    public void deleteMacro(long macroId) {
        List<Macro> macros = getMacros();
        macros.removeIf(macro -> macro.getId() == macroId);
        saveMacros(macros);
    }
    
    public List<Macro> getMacros() {
        List<Macro> macros = new ArrayList<>();
        String json = prefs.getString(KEY_MACROS, "[]");
        
        try {
            JSONArray jsonArray = new JSONArray(json);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                Macro macro = new Macro();
                macro.setId(jsonObject.getLong("id"));
                macro.setName(jsonObject.getString("name"));
                
                JSONArray commandsArray = jsonObject.getJSONArray("commands");
                List<MacroCommand> commands = new ArrayList<>();
                for (int j = 0; j < commandsArray.length(); j++) {
                    JSONObject cmdObj = commandsArray.getJSONObject(j);
                    MacroCommand cmd = new MacroCommand();
                    cmd.setType(cmdObj.getString("type"));
                    cmd.setDevice(cmdObj.getString("device"));
                    cmd.setCommand(cmdObj.getString("command"));
                    cmd.setDelay(cmdObj.getLong("delay"));
                    commands.add(cmd);
                }
                macro.setCommands(commands);
                macros.add(macro);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        
        return macros;
    }
    
    private void saveMacros(List<Macro> macros) {
        try {
            JSONArray jsonArray = new JSONArray();
            for (Macro macro : macros) {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("id", macro.getId());
                jsonObject.put("name", macro.getName());
                
                JSONArray commandsArray = new JSONArray();
                for (MacroCommand cmd : macro.getCommands()) {
                    JSONObject cmdObj = new JSONObject();
                    cmdObj.put("type", cmd.getType());
                    cmdObj.put("device", cmd.getDevice());
                    cmdObj.put("command", cmd.getCommand());
                    cmdObj.put("delay", cmd.getDelay());
                    commandsArray.put(cmdObj);
                }
                jsonObject.put("commands", commandsArray);
                jsonArray.put(jsonObject);
            }
            prefs.edit().putString(KEY_MACROS, jsonArray.toString()).apply();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
    
    public void recordMacro(String name) {
        // TODO: Implement macro recording
    }
    
    public static class Macro {
        private long id;
        private String name;
        private List<MacroCommand> commands;
        
        public long getId() { return id; }
        public void setId(long id) { this.id = id; }
        
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        
        public List<MacroCommand> getCommands() { return commands; }
        public void setCommands(List<MacroCommand> commands) { this.commands = commands; }
    }
    
    public static class MacroCommand {
        private String type; // "ir", "delay", "wifi"
        private String device;
        private String command;
        private long delay; // milliseconds
        
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        
        public String getDevice() { return device; }
        public void setDevice(String device) { this.device = device; }
        
        public String getCommand() { return command; }
        public void setCommand(String command) { this.command = command; }
        
        public long getDelay() { return delay; }
        public void setDelay(long delay) { this.delay = delay; }
    }
}









