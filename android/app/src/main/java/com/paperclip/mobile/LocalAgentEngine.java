package com.paperclip.mobile;

import java.util.Locale;

public final class LocalAgentEngine {
    public static final class Result {
        public final boolean success;
        public final String message;
        Result(boolean success, String message) { this.success=success; this.message=message; }
    }

    private final LocalStore store;
    public LocalAgentEngine(LocalStore store) { this.store=store; }

    public Result execute(String input) {
        String raw = input == null ? "" : input.trim();
        String command = raw.toLowerCase(Locale.ROOT);
        boolean ok = false;
        String message;

        if (command.isEmpty()) {
            message = "Please enter an instruction.";
        } else if (command.equals("help")) {
            ok = true;
            message = "Supported local instructions:\n"
                    + "create company: <name>\ncreate project: <name>\n"
                    + "create task: <name>\ncreate agent: <name>\n"
                    + "list companies|projects|tasks|agents\n"
                    + "count companies|projects|tasks|agents\n"
                    + "This local rules agent does not call cloud AI or execute shell commands.";
        } else if (command.startsWith("create ")) {
            int colon = raw.indexOf(':');
            if (colon < 0) {
                message = "Use the format: create project: Project name";
            } else {
                String kind = command.substring(7, colon).trim();
                String name = raw.substring(colon + 1).trim();
                String type = pluralType(kind);
                if (type == null) {
                    message = "Supported record types: company, project, task, agent.";
                } else if (name.isEmpty() || name.length() > 120) {
                    message = "Name must contain 1–120 characters.";
                } else {
                    store.add(type, name, "Created by Local Rules Agent");
                    ok = true;
                    message = "Created " + singular(type) + ": " + name;
                }
            }
        } else if (command.startsWith("list ")) {
            String type = pluralType(command.substring(5).trim());
            if (type == null) {
                message = "Choose companies, projects, tasks, or agents.";
            } else {
                java.util.List<LocalStore.Entry> entries = store.list(type);
                StringBuilder out = new StringBuilder();
                out.append(entries.size()).append(" ").append(type).append(":");
                for (LocalStore.Entry e : entries) out.append("\n• ").append(e.title);
                ok = true;
                message = out.toString();
            }
        } else if (command.startsWith("count ")) {
            String type = pluralType(command.substring(6).trim());
            if (type == null) {
                message = "Choose companies, projects, tasks, or agents.";
            } else {
                ok = true;
                message = "There are " + store.count(type) + " " + type + " in this workspace.";
            }
        } else {
            message = "I couldn't run that instruction locally. Type 'help' to see supported commands.";
        }

        store.logActivity(raw, ok ? "SUCCESS" : "NEEDS_INPUT", message);
        return new Result(ok, message);
    }

    private String pluralType(String value) {
        if (value.equals("company") || value.equals("companies")) return "companies";
        if (value.equals("project") || value.equals("projects")) return "projects";
        if (value.equals("task") || value.equals("tasks")) return "tasks";
        if (value.equals("agent") || value.equals("agents")) return "agents";
        return null;
    }

    private String singular(String type) {
        if (type.equals("companies")) return "company";
        if (type.equals("projects")) return "project";
        if (type.equals("tasks")) return "task";
        return "agent";
    }
}
