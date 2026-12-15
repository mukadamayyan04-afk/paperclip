package com.paperclip.mobile;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.List;

public class MainActivity extends Activity {
    private static final int BG = Color.rgb(6, 10, 20);
    private static final int PANEL = Color.rgb(15, 24, 40);
    private static final int CYAN = Color.rgb(0, 229, 255);
    private static final int MUTED = Color.rgb(145, 163, 187);
    private LocalStore store;
    private LinearLayout root, content;
    private String section = "Overview";

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        store = new LocalStore(this);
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
        TextView brand = label("P A P E R C L I P", 17, CYAN, true); header.addView(brand);
        TextView heading = label("Local workspace", 25, Color.WHITE, true);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1,-2); hp.topMargin=dp(18); header.addView(heading,hp);
        TextView sub = label("On-device mode  •  Data stays on this phone", 12, MUTED, false);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1,-2); sp.topMargin=dp(5); header.addView(sub,sp);
        root.addView(header);

        ScrollView scroll = new ScrollView(this);
        content = column(); content.setPadding(dp(18),dp(4),dp(18),dp(24));
        scroll.addView(content); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));

        if ("Overview".equals(section)) showOverview();
        else showEntries(section);

        LinearLayout nav = new LinearLayout(this); nav.setPadding(dp(8),dp(8),dp(8),dp(10)); nav.setBackgroundColor(PANEL);
        String[] tabs={"Overview","Companies","Projects","Agents","Tasks","Activity"};
        for (String tab:tabs) {
            TextView b=label(tab,10,section.equals(tab)?CYAN:MUTED,true);
            b.setGravity(Gravity.CENTER); b.setPadding(dp(3),dp(12),dp(3),dp(12));
            nav.addView(b,new LinearLayout.LayoutParams(0,-2,1));
            b.setOnClickListener(v->{section=tab;render();});
        }
        root.addView(nav); setContentView(root);
    }

    private void showOverview() {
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
        TextView note=label("This is the first offline foundation, not yet the full Paperclip server port.",11,MUTED,false);
        LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(-1,-2); np.topMargin=dp(18); content.addView(note,np);
    }

    private void showEntries(String type) {
        LinearLayout top=new LinearLayout(this); top.setGravity(Gravity.CENTER_VERTICAL);
        top.addView(label(type,19,Color.WHITE,true),new LinearLayout.LayoutParams(0,-2,1));
        Button add=new Button(this); add.setText("+ Add"); add.setAllCaps(false); add.setTextColor(BG); add.setBackground(shape(CYAN,12));
        top.addView(add); content.addView(top);
        add.setOnClickListener(v->showAddDialog(type));
        List<LocalStore.Entry> entries=store.list(type.toLowerCase());
        if(entries.isEmpty()) {
            TextView empty=label("Nothing here yet. Tap + Add to create your first local record.",13,MUTED,false);
            LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(-1,-2); ep.topMargin=dp(22); content.addView(empty,ep);
        }
        for(LocalStore.Entry e:entries) {
            LinearLayout card=column(); card.setPadding(dp(15),dp(14),dp(15),dp(14)); card.setBackground(shape(PANEL,14));
            LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2); cp.topMargin=dp(10); content.addView(card,cp);
            card.addView(label(e.title,15,Color.WHITE,true));
            if(!e.detail.isEmpty()) { TextView detail=label(e.detail,12,MUTED,false); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.topMargin=dp(5); card.addView(detail,p); }
            TextView remove=label("Delete",11,Color.rgb(255,125,125),true); remove.setGravity(Gravity.RIGHT);
            LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,-2); rp.topMargin=dp(8); card.addView(remove,rp);
            remove.setOnClickListener(v->new AlertDialog.Builder(this).setMessage("Delete this local record?").setNegativeButton("Cancel",null).setPositiveButton("Delete",(d,w)->{store.delete(e.id);render();}).show());
        }
    }

    private void showAddDialog(String type) {
        LinearLayout form=column(); form.setPadding(dp(20),dp(8),dp(20),0);
        EditText title=new EditText(this); title.setSingleLine(true); title.setHint(type.substring(0,type.length()-1)+" name"); form.addView(title);
        EditText detail=new EditText(this); detail.setHint("Description (optional)"); form.addView(detail);
        new AlertDialog.Builder(this).setTitle("Add "+type.substring(0,type.length()-1)).setView(form)
            .setNegativeButton("Cancel",null).setPositiveButton("Save",(d,w)->{
                String value=title.getText().toString().trim();
                if(!value.isEmpty()) store.add(type.toLowerCase(),value,detail.getText().toString().trim());
                render();
            }).show();
    }

    @Override protected void onDestroy() { if(store!=null) store.close(); super.onDestroy(); }
}
