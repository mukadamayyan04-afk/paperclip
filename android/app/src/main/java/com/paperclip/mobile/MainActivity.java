package com.paperclip.mobile;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.PopupMenu;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebSettings;
import android.content.SharedPreferences;
import android.net.Uri;
import java.util.List;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int BG = Color.rgb(6, 10, 20);
    private static final int PANEL = Color.rgb(15, 24, 40);
    private static final int CYAN = Color.rgb(0, 229, 255);
    private static final int MUTED = Color.rgb(145, 163, 187);
    private LocalStore store;
    private LocalAgentEngine agent;
    private LinearLayout root, content;
    private String section = "Overview";

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        store = new LocalStore(this);
        agent = new LocalAgentEngine(store);
        render();
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density + .5f); }
    private TextView label(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }
    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l;
    }
    private void render() {
        root = column(); root.setBackgroundColor(BG);
        LinearLayout header = column(); header.setPadding(dp(22),dp(24),dp(22),dp(18));
        LinearLayout headerTop=new LinearLayout(this); headerTop.setGravity(Gravity.CENTER_VERTICAL);
        TextView brand = label("P A P E R C L I P", 17, CYAN, true);
        headerTop.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        Button menuButton=new Button(this); menuButton.setText("Menu"); menuButton.setAllCaps(false);
        menuButton.setContentDescription("Open Companies and Activity menu");
        headerTop.addView(menuButton); menuButton.setOnClickListener(v->showOverflowMenu(menuButton));
        header.addView(headerTop);
        TextView heading = label("Local workspace", 25, Color.WHITE, true);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1,-2); hp.topMargin=dp(18); header.addView(heading,hp);
        TextView sub = label("On-device mode  •  Data stays on this phone", 12, MUTED, false);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1,-2); sp.topMargin=dp(5); header.addView(sub,sp);
        root.addView(header);

        ScrollView scroll = new ScrollView(this);
        content = column(); content.setPadding(dp(18),dp(4),dp(18),dp(24));
        scroll.addView(content); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));

        if ("Overview".equals(section)) showOverview();
        else if ("Agents".equals(section)) showAgents();
        else if ("Activity".equals(section)) showActivity();
        else showEntries(section);

        LinearLayout nav = new LinearLayout(this); nav.setPadding(dp(8),dp(8),dp(8),dp(10)); nav.setBackgroundColor(PANEL);
        String[] tabs={"Overview","Projects","Agents","Tasks"};
        for (String tab:tabs) {
            TextView b=label(tab,10,section.equals(tab)?CYAN:MUTED,true);
            b.setGravity(Gravity.CENTER); b.setPadding(dp(3),dp(12),dp(3),dp(12));
            b.setContentDescription("Open "+tab);
            nav.addView(b,new LinearLayout.LayoutParams(0,-2,1));
            b.setOnClickListener(v->{section=tab;render();});
        }
        root.addView(nav); setContentView(root);
    }

    private void showOverflowMenu(View anchor) {
        PopupMenu menu=new PopupMenu(this,anchor);
        menu.getMenu().add("Companies");
        menu.getMenu().add("Activity");
        menu.getMenu().add("Connect Paperclip server");
        menu.setOnMenuItemClickListener(item->{
            if ("Connect Paperclip server".equals(item.getTitle().toString())) { showServerConnectDialog(); return true; }
            section=item.getTitle().toString();
            render();
            return true;
        });
        menu.show();
    }

    private void showOverview() {
        LinearLayout connectCard=column(); connectCard.setPadding(dp(16),dp(15),dp(16),dp(15)); connectCard.setBackground(shape(PANEL,16));
        LinearLayout.LayoutParams connectLp=new LinearLayout.LayoutParams(-1,-2); connectLp.bottomMargin=dp(14); content.addView(connectCard,connectLp);
        connectCard.addView(label("Full Paperclip server",16,Color.WHITE,true));
        connectCard.addView(label("Connect to your self-hosted Paperclip instance to use its original web interface and server APIs.",12,MUTED,false));
        Button connect=new Button(this); connect.setText("Connect server"); connect.setAllCaps(false);
        LinearLayout.LayoutParams connectBtnLp=new LinearLayout.LayoutParams(-1,-2); connectBtnLp.topMargin=dp(8); connectCard.addView(connect,connectBtnLp);
        connect.setOnClickListener(v->showServerConnectDialog());
        TextView title=label("Your workspace",18,Color.WHITE,true); content.addView(title);
        TextView desc=label("Create and organize local workspace records. Cloud agents and remote integrations are not connected in this offline edition.",12,MUTED,false);
        LinearLayout.LayoutParams descLp=new LinearLayout.LayoutParams(-1,-2); descLp.topMargin=dp(7); content.addView(desc,descLp);
        String[] types={"Companies","Projects","Agents","Tasks"};
        for(String type:types) {
            LinearLayout card=column(); card.setPadding(dp(16),dp(14),dp(16),dp(14)); card.setBackground(shape(PANEL,16));
            LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2); cp.topMargin=dp(12); content.addView(card,cp);
            TextView name=label(type,15,Color.WHITE,true); card.addView(name);
            TextView count=label(String.valueOf(store.count(type.toLowerCase())),25,CYAN,true);
            LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(-1,-2); np.topMargin=dp(5); card.addView(count,np);
            card.setOnClickListener(v->{section=type;render();});
        }
        TextView note=label("Local mode: records and supported agent instructions run on this phone. Cloud AI, remote runners and server integrations are not connected.",11,MUTED,false);
        LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(-1,-2); np.topMargin=dp(18); content.addView(note,np);
    }

    private void showEntries(String type) {
        LinearLayout top=new LinearLayout(this); top.setGravity(Gravity.CENTER_VERTICAL);
        top.addView(label(type,19,Color.WHITE,true),new LinearLayout.LayoutParams(0,-2,1));
        Button add=new Button(this); add.setText("+ Add"); add.setAllCaps(false); add.setTextColor(BG); add.setBackground(shape(CYAN,12));
        top.addView(add); content.addView(top);
        add.setOnClickListener(v->showAddDialog(type));
        EditText search=new EditText(this);
        search.setSingleLine(true);
        search.setHint("Search "+type.toLowerCase()+" by name or description");
        search.setTextColor(Color.WHITE);
        search.setHintTextColor(MUTED);
        search.setBackground(shape(PANEL,12));
        search.setPadding(dp(14),dp(10),dp(14),dp(10));
        LinearLayout.LayoutParams searchLp=new LinearLayout.LayoutParams(-1,-2);
        searchLp.topMargin=dp(12); content.addView(search,searchLp);
        TextView filterInfo=label("",11,MUTED,false);
        LinearLayout.LayoutParams infoLp=new LinearLayout.LayoutParams(-1,-2);
        infoLp.topMargin=dp(6); content.addView(filterInfo,infoLp);
        List<LocalStore.Entry> entries=store.list(type.toLowerCase());
        filterInfo.setText(entries.size()+" records");
        if(entries.isEmpty()) {
            TextView empty=label("Nothing here yet. Tap + Add to create your first local record.",13,MUTED,false);
            LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(-1,-2); ep.topMargin=dp(22); content.addView(empty,ep);
        }
        for(LocalStore.Entry e:entries) {
            LinearLayout card=column(); card.setPadding(dp(15),dp(14),dp(15),dp(14)); card.setBackground(shape(PANEL,14));
            LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2); cp.topMargin=dp(10); content.addView(card,cp);
            card.setTag((e.title+" "+e.detail).toLowerCase(Locale.ROOT));
            card.addView(label(e.title,15,Color.WHITE,true));
            if(!e.detail.isEmpty()) { TextView detail=label(e.detail,12,MUTED,false); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.topMargin=dp(5); card.addView(detail,p); }
            if ("projects".equals(type.toLowerCase()) && e.companyId != null) {
                TextView relation=label("COMPANY  •  "+store.titleFor(e.companyId),11,CYAN,false);
                LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.topMargin=dp(6); card.addView(relation,p);
            }
            if ("tasks".equals(type.toLowerCase())) {
                if (e.projectId != null) {
                    TextView relation=label("PROJECT  •  "+store.titleFor(e.projectId),11,CYAN,false);
                    LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.topMargin=dp(6); card.addView(relation,p);
                }
                TextView assignee=label("ASSIGNED  •  "+(e.assignedAgentId == null ? "Unassigned" : store.titleFor(e.assignedAgentId)),11,MUTED,false);
                LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-1,-2); ap.topMargin=dp(5); card.addView(assignee,ap);
                Button assign=new Button(this); assign.setText("Assign agent"); assign.setAllCaps(false);
                LinearLayout.LayoutParams assignLp=new LinearLayout.LayoutParams(-1,-2); assignLp.topMargin=dp(5); card.addView(assign,assignLp);
                assign.setOnClickListener(v->showAssignAgentDialog(e));
            }
            if ("tasks".equals(type.toLowerCase())) {
                TextView status=label("STATUS  •  "+e.status.replace("_"," "),11,CYAN,true);
                LinearLayout.LayoutParams statusLp=new LinearLayout.LayoutParams(-1,-2); statusLp.topMargin=dp(8); card.addView(status,statusLp);
                if (!"COMPLETED".equals(e.status)) {
                    Button action=new Button(this);
                    action.setText("IN_PROGRESS".equals(e.status) ? "Mark completed" : "Start task");
                    action.setAllCaps(false);
                    LinearLayout.LayoutParams actionLp=new LinearLayout.LayoutParams(-1,-2); actionLp.topMargin=dp(6); card.addView(action,actionLp);
                    action.setOnClickListener(v->{
                        boolean completing="IN_PROGRESS".equals(e.status);
                        String next=completing ? "COMPLETED" : "IN_PROGRESS";
                        store.updateStatus(e.id,next);
                        store.logActivity("Task: "+e.title,next,completing ? "Task marked completed." : "Task moved to in progress.");
                        render();
                    });
                } else {
                    Button reopen=new Button(this); reopen.setText("Reopen task"); reopen.setAllCaps(false);
                    LinearLayout.LayoutParams reopenLp=new LinearLayout.LayoutParams(-1,-2); reopenLp.topMargin=dp(6); card.addView(reopen,reopenLp);
                    reopen.setOnClickListener(v->{store.updateStatus(e.id,"OPEN");store.logActivity("Task: "+e.title,"OPEN","Task reopened.");render();});
                }
            }
            LinearLayout actions=new LinearLayout(this); actions.setGravity(Gravity.RIGHT);
            TextView edit=label("Edit",11,CYAN,true); edit.setPadding(dp(12),dp(8),dp(12),dp(8));
            TextView remove=label("Delete",11,Color.rgb(255,125,125),true); remove.setPadding(dp(12),dp(8),dp(4),dp(8));
            actions.addView(edit); actions.addView(remove);
            LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,-2); rp.topMargin=dp(6); card.addView(actions,rp);
            edit.setOnClickListener(v->showEditDialog(e));
            remove.setOnClickListener(v->new AlertDialog.Builder(this).setMessage("Delete this local record? Linked records will remain but their link to this item will be cleared.").setNegativeButton("Cancel",null).setPositiveButton("Delete",(d,w)->{store.delete(e.id);render();}).show());
        }
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s,int start,int count,int after) {}
            @Override public void onTextChanged(CharSequence s,int start,int before,int count) {
                String query=s.toString().trim().toLowerCase(Locale.ROOT);
                int visible=0;
                for(int i=0;i<content.getChildCount();i++) {
                    View child=content.getChildAt(i);
                    Object tag=child.getTag();
                    if(tag instanceof String) {
                        boolean match=query.isEmpty() || ((String)tag).contains(query);
                        child.setVisibility(match ? View.VISIBLE : View.GONE);
                        if(match) visible++;
                    }
                }
                filterInfo.setText(query.isEmpty() ? entries.size()+" records" : visible+" of "+entries.size()+" matching records");
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void showAgents() {
        LinearLayout panel=column(); panel.setPadding(dp(16),dp(16),dp(16),dp(16)); panel.setBackground(shape(PANEL,16));
        content.addView(panel);
        panel.addView(label("Local Rules Agent",17,Color.WHITE,true));
        TextView desc=label("Executes a small, explicit set of on-device workspace commands. No cloud model, shell access, or remote runner is used.",12,MUTED,false);
        LinearLayout.LayoutParams dp1=new LinearLayout.LayoutParams(-1,-2); dp1.topMargin=dp(6); panel.addView(desc,dp1);
        Button run=new Button(this); run.setText("Run instruction"); run.setAllCaps(false); run.setTextColor(BG); run.setBackground(shape(CYAN,12));
        LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,-2); rp.topMargin=dp(12); panel.addView(run,rp);
        run.setOnClickListener(v->showAgentInput());
        Button help=new Button(this); help.setText("Show supported commands"); help.setAllCaps(false); panel.addView(help);
        help.setOnClickListener(v->showAgentResult(agent.execute("help")));
        TextView saved=label("Saved agent profiles",15,Color.WHITE,true);
        LinearLayout.LayoutParams slp=new LinearLayout.LayoutParams(-1,-2); slp.topMargin=dp(20); content.addView(saved,slp);
        addEntryList("agents");
        Button add=new Button(this); add.setText("+ Add profile"); add.setAllCaps(false); content.addView(add);
        add.setOnClickListener(v->showAddDialog("Agents"));
    }

    private void addEntryList(String type) {
        for(LocalStore.Entry e:store.list(type)) {
            LinearLayout card=column(); card.setPadding(dp(14),dp(12),dp(14),dp(12)); card.setBackground(shape(PANEL,12));
            LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2); cp.topMargin=dp(8); content.addView(card,cp);
            card.addView(label(e.title,14,Color.WHITE,true));
            if(!e.detail.isEmpty()) card.addView(label(e.detail,11,MUTED,false));
            LinearLayout actions=new LinearLayout(this); actions.setGravity(Gravity.RIGHT);
            TextView edit=label("Edit",11,CYAN,true); edit.setPadding(dp(12),dp(8),dp(12),dp(8));
            TextView remove=label("Delete",11,Color.rgb(255,125,125),true); remove.setPadding(dp(12),dp(8),dp(4),dp(8));
            actions.addView(edit); actions.addView(remove); card.addView(actions);
            edit.setOnClickListener(v->showEditDialog(e));
            remove.setOnClickListener(v->new AlertDialog.Builder(this).setMessage("Delete this agent profile? Tasks assigned to it will become unassigned.").setNegativeButton("Cancel",null).setPositiveButton("Delete",(d,w)->{store.delete(e.id);store.logActivity("Delete agent: "+e.title,"UPDATED","Agent profile deleted; linked tasks unassigned.");render();}).show());
        }
    }

    private void showAgentInput() {
        EditText input=new EditText(this); input.setHint("e.g. create project: My Project"); input.setMinLines(2);
        new AlertDialog.Builder(this).setTitle("Local agent instruction").setView(input)
            .setNegativeButton("Cancel",null).setPositiveButton("Run",(d,w)->showAgentResult(agent.execute(input.getText().toString()))).show();
    }

    private void showAgentResult(LocalAgentEngine.Result result) {
        new AlertDialog.Builder(this).setTitle(result.success ? "Completed" : "Not completed")
            .setMessage(result.message).setPositiveButton("OK",(d,w)->render()).show();
    }

    private void showActivity() {
        content.addView(label("Recent local runs",19,Color.WHITE,true));
        List<LocalStore.ActivityEntry> items=store.listActivity();
        if(items.isEmpty()) {
            TextView empty=label("No agent activity yet. Open Agents and run a supported instruction.",13,MUTED,false);
            LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(-1,-2); ep.topMargin=dp(18); content.addView(empty,ep);
        }
        for(LocalStore.ActivityEntry item:items) {
            LinearLayout card=column(); card.setPadding(dp(14),dp(12),dp(14),dp(12)); card.setBackground(shape(PANEL,12));
            LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2); cp.topMargin=dp(9); content.addView(card,cp);
            card.addView(label(item.status+"  •  "+item.createdAt,10,CYAN,true));
            TextView instruction=label(item.instruction,14,Color.WHITE,true);
            LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(-1,-2); ip.topMargin=dp(5); card.addView(instruction,ip);
            TextView output=label(item.result,12,MUTED,false);
            LinearLayout.LayoutParams op=new LinearLayout.LayoutParams(-1,-2); op.topMargin=dp(5); card.addView(output,op);
        }
    }

    private Spinner addPicker(LinearLayout form, String hint, String recordType) {
        List<LocalStore.Entry> items=store.list(recordType);
        ArrayList<String> labels=new ArrayList<>();
        labels.add(hint);
        for(LocalStore.Entry item:items) labels.add(item.title);
        ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,labels);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        Spinner picker=new Spinner(this); picker.setAdapter(adapter);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.topMargin=dp(8); form.addView(picker,p);
        return picker;
    }

    private Long selectedId(Spinner picker, String recordType) {
        int index=picker.getSelectedItemPosition();
        if(index<=0) return null;
        List<LocalStore.Entry> items=store.list(recordType);
        return index-1<items.size() ? items.get(index-1).id : null;
    }

    private void showAssignAgentDialog(LocalStore.Entry task) {
        LinearLayout form=column(); form.setPadding(dp(20),dp(8),dp(20),0);
        Spinner agents=addPicker(form,"Unassigned", "agents");
        new AlertDialog.Builder(this).setTitle("Assign agent to "+task.title).setView(form)
            .setNegativeButton("Cancel",null).setPositiveButton("Save",(d,w)->{
                Long agentId=selectedId(agents,"agents");
                store.assignAgent(task.id,agentId);
                store.logActivity("Assign agent: "+task.title,"UPDATED",agentId==null?"Task unassigned.":"Assigned to "+store.titleFor(agentId)+".");
                render();
            }).show();
    }

    private void showEditDialog(LocalStore.Entry entry) {
        LinearLayout form=column(); form.setPadding(dp(20),dp(8),dp(20),0);
        EditText title=new EditText(this); title.setSingleLine(true); title.setText(entry.title); form.addView(title);
        EditText detail=new EditText(this); detail.setText(entry.detail); detail.setHint("Description (optional)"); form.addView(detail);
        Spinner company=null, project=null, assigned=null;
        if ("projects".equals(entry.type)) company=addPicker(form,"No company link","companies");
        if ("tasks".equals(entry.type)) {
            project=addPicker(form,"No project link","projects");
            assigned=addPicker(form,"Unassigned","agents");
        }
        if(company!=null && entry.companyId!=null) setPickerSelection(company,"companies",entry.companyId);
        if(project!=null && entry.projectId!=null) setPickerSelection(project,"projects",entry.projectId);
        if(assigned!=null && entry.assignedAgentId!=null) setPickerSelection(assigned,"agents",entry.assignedAgentId);
        final Spinner companyChoice=company, projectChoice=project, agentChoice=assigned;
        new AlertDialog.Builder(this).setTitle("Edit "+entry.title).setView(form)
            .setNegativeButton("Cancel",null).setPositiveButton("Save",(d,w)->{
                String value=title.getText().toString().trim();
                if(value.isEmpty()) {
                    new AlertDialog.Builder(this).setMessage("Name cannot be empty.").setPositiveButton("OK",null).show();
                    return;
                }
                Long companyId=companyChoice==null?null:selectedId(companyChoice,"companies");
                Long projectId=projectChoice==null?null:selectedId(projectChoice,"projects");
                Long agentId=agentChoice==null?null:selectedId(agentChoice,"agents");
                store.updateEntry(entry.id,value,detail.getText().toString().trim(),companyId,projectId,agentId);
                store.logActivity("Edit record: "+value,"UPDATED","Local record details and links updated.");
                render();
            }).show();
    }

    private void setPickerSelection(Spinner picker, String type, long id) {
        List<LocalStore.Entry> items=store.list(type);
        for(int i=0;i<items.size();i++) if(items.get(i).id==id) { picker.setSelection(i+1); return; }
    }

    private String recordLabel(String type) {
        if ("companies".equals(type)) return "Company";
        if ("projects".equals(type)) return "Project";
        if ("agents".equals(type)) return "Agent";
        if ("tasks".equals(type)) return "Task";
        return "Record";
    }

    private void showAddDialog(String type) {
        LinearLayout form=column(); form.setPadding(dp(20),dp(8),dp(20),0);
        EditText title=new EditText(this); title.setSingleLine(true); title.setHint(recordLabel(type)+" name"); form.addView(title);
        EditText detail=new EditText(this); detail.setHint("Description (optional)"); form.addView(detail);
        Spinner companyPicker=null, projectPicker=null, agentPicker=null;
        if ("projects".equals(type.toLowerCase())) companyPicker=addPicker(form,"No company link","companies");
        if ("tasks".equals(type.toLowerCase())) {
            projectPicker=addPicker(form,"No project link","projects");
            agentPicker=addPicker(form,"Unassigned","agents");
        }
        final Spinner companyChoice=companyPicker, projectChoice=projectPicker, agentChoice=agentPicker;
        new AlertDialog.Builder(this).setTitle("Add "+recordLabel(type)).setView(form)
            .setNegativeButton("Cancel",null).setPositiveButton("Save",(d,w)->{
                String value=title.getText().toString().trim();
                if(!value.isEmpty()) {
                    Long companyId=companyChoice==null?null:selectedId(companyChoice,"companies");
                    Long projectId=projectChoice==null?null:selectedId(projectChoice,"projects");
                    Long agentId=agentChoice==null?null:selectedId(agentChoice,"agents");
                    store.add(type.toLowerCase(),value,detail.getText().toString().trim(),companyId,projectId,agentId);
                }
                render();
            }).show();
    }


    private void showServerConnectDialog() {
        SharedPreferences prefs=getSharedPreferences("paperclip_connection",MODE_PRIVATE);
        EditText url=new EditText(this); url.setSingleLine(true); url.setInputType( android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_URI );
        url.setHint("https://your-paperclip-host");
        url.setText(prefs.getString("server_url",""));
        new AlertDialog.Builder(this).setTitle("Connect Paperclip server").setMessage("Enter the HTTPS address of your running Paperclip instance. The server must already be deployed and reachable from this phone.")
            .setView(url).setNegativeButton("Cancel",null).setNeutralButton("Forget", (d,w)->{prefs.edit().remove("server_url").apply();})
            .setPositiveButton("Connect",(d,w)->{
                String value=url.getText().toString().trim();
                Uri parsed=Uri.parse(value);
                if(!("https".equalsIgnoreCase(parsed.getScheme())) || parsed.getHost()==null) {
                    new AlertDialog.Builder(this).setMessage("Use a valid HTTPS URL. Plain HTTP connections are not enabled.").setPositiveButton("OK",null).show();
                    return;
                }
                prefs.edit().putString("server_url",value).apply();
                openPaperclipServer(value);
            }).show();
    }

    private void openPaperclipServer(String address) {
        WebView web=new WebView(this);
        WebSettings settings=web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        web.setWebViewClient(new WebViewClient());
        web.loadUrl(address);
        setContentView(web);
    }

    @Override public void onBackPressed() {
        View current=findViewById(android.R.id.content);
        if(current instanceof android.view.ViewGroup) {
            android.view.View child=((android.view.ViewGroup)current).getChildAt(0);
            if(child instanceof WebView && ((WebView)child).canGoBack()) { ((WebView)child).goBack(); return; }
        }
        if(store!=null) render(); else super.onBackPressed();
    }

    @Override protected void onDestroy() { if(store!=null) store.close(); super.onDestroy(); }
}
