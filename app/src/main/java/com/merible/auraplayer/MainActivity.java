package com.merible.auraplayer;
import android.app.*;
import android.os.*;
import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;
import android.view.*;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import java.util.*;

public class MainActivity extends Activity {
 int bg=0xff090a10,panel=0xff171824,cyan=0xff55ddff,purple=0xffb28aff,white=0xfff0efff;
 LinearLayout root,body,bar; TextView now; MediaPlayer player;
 ArrayList<Uri> tracks=new ArrayList<>(); ArrayList<String> titles=new ArrayList<>(), albums=new ArrayList<>();
 int current=-1; String tab="Albums"; boolean reverse=false;
 int dp(int x){return Math.round(x*getResources().getDisplayMetrics().density);}
 TextView label(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setGravity(17);return t;}
 GradientDrawable shape(int color){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(10));d.setStroke(dp(1),0xff35364c);return d;}
 public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);
 root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(bg);setContentView(root);
 TextView h=label("MERIBLE  /  AURA PLAYER",20,cyan);h.setPadding(0,dp(12),0,dp(12));root.addView(h);
 body=new LinearLayout(this);body.setOrientation(1);root.addView(body,new LinearLayout.LayoutParams(-1,0,1));
 now=label("♪  Nothing playing",14,purple);root.addView(now);now.setOnClickListener(v->show("Playing"));
 bar=new LinearLayout(this);bar.setBackgroundColor(panel);root.addView(bar);
 if(android.os.Build.VERSION.SDK_INT>=33 && checkSelfPermission(android.Manifest.permission.READ_MEDIA_AUDIO)!=0)requestPermissions(new String[]{android.Manifest.permission.READ_MEDIA_AUDIO},1);
 else if(android.os.Build.VERSION.SDK_INT<33 && checkSelfPermission(android.Manifest.permission.READ_EXTERNAL_STORAGE)!=0)requestPermissions(new String[]{android.Manifest.permission.READ_EXTERNAL_STORAGE},1);
 else load();
 show("Albums");}
 public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);load();show("Albums");}
 void load(){tracks.clear();titles.clear();albums.clear();Uri base=MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
 try(Cursor c=getContentResolver().query(base,new String[]{"_id","title","artist","album"},null,null,"title ASC")){
 if(c!=null)while(c.moveToNext()){tracks.add(ContentUris.withAppendedId(base,c.getLong(0)));titles.add(c.getString(1)+" — "+c.getString(2));albums.add(c.getString(3)==null?"Unknown album":c.getString(3));}
 }catch(Exception e){Toast.makeText(this,"Allow audio access to scan music",0).show();}}
 void show(String name){tab=name;body.removeAllViews();bar.removeAllViews();
 String[] names={"Playing","Albums","YouTube","Lists","Search","Options"};
 String[] icons={"▶","◉","▷","≡","⌕","⚙"};
 for(int i=0;i<names.length;i++){final String n=names[i];TextView t=label(icons[i]+"\n"+n,11,n.equals(tab)?cyan:purple);t.setPadding(0,dp(8),0,dp(8));bar.addView(t,new LinearLayout.LayoutParams(0,-2,1));t.setOnClickListener(v->show(n));}
 if(name.equals("Albums")){albumGrid();return;}
 if(name.equals("Search")){search(false);return;}
 if(name.equals("YouTube")){search(true);return;}
 if(name.equals("Playing")){TextView t=label(current>=0&&current<titles.size()?titles.get(current):"No track selected",22,white);body.addView(t,new LinearLayout.LayoutParams(-1,0,1));LinearLayout controls=new LinearLayout(this);body.addView(controls);for(String s:new String[]{"⏮","▶ / Ⅱ","⏭"}){Button b=new Button(this);b.setText(s);controls.addView(b,new LinearLayout.LayoutParams(0,-2,1));b.setOnClickListener(v->{if(s.equals("⏮"))play(Math.max(0,current-1));else if(s.equals("⏭"))play(current+1);else toggle();});}return;}
 TextView t=label(name.equals("Lists")?"Playlists — coming soon":"Merible Aura Player",18,purple);body.addView(t);
 }
 void albumGrid(){TextView head=label("Albums   •   "+new HashSet<>(albums).size()+"   ↕",17,cyan);body.addView(head);head.setOnClickListener(v->{reverse=!reverse;show("Albums");});
 ScrollView scroll=new ScrollView(this);body.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout grid=new LinearLayout(this);grid.setOrientation(1);scroll.addView(grid);
 ArrayList<String> unique=new ArrayList<>(new TreeSet<>(albums));if(reverse)Collections.reverse(unique);LinearLayout row=null;
 for(int i=0;i<unique.size();i++){if(i%3==0){row=new LinearLayout(this);grid.addView(row);}String a=unique.get(i);TextView t=label("♫\n\n"+a,16,white);t.setMaxLines(5);t.setBackground(shape(panel));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(135),1);lp.setMargins(dp(4),dp(5),dp(4),dp(5));row.addView(t,lp);t.setOnClickListener(v->songs(a));}
 if(row!=null)while(row.getChildCount()<3)row.addView(new View(this),new LinearLayout.LayoutParams(0,dp(135),1));}
 void songs(String album){body.removeAllViews();TextView h=label(album,20,cyan);body.addView(h);ArrayList<Integer> ids=new ArrayList<>();for(int i=0;i<albums.size();i++)if(albums.get(i).equals(album))ids.add(i);list(ids);}
 void list(ArrayList<Integer> ids){ArrayList<String> names=new ArrayList<>();for(int i:ids)names.add(titles.get(i));ListView l=new ListView(this);l.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_list_item_1,names));body.addView(l,new LinearLayout.LayoutParams(-1,0,1));l.setOnItemClickListener((a,v,i,id)->play(ids.get(i)));}
 void search(boolean yt){EditText q=new EditText(this);q.setSingleLine(true);q.setHint(yt?"Search YouTube music":"Search local songs");body.addView(q);
 if(yt){Button b=new Button(this);b.setText("Search YouTube");body.addView(b);b.setOnClickListener(v->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.youtube.com/results?search_query="+Uri.encode(q.getText().toString()))));}catch(Exception e){Toast.makeText(this,"No YouTube app or browser",0).show();}});}
 else {Button b=new Button(this);b.setText("Search");body.addView(b);b.setOnClickListener(v->{while(body.getChildCount()>2)body.removeViewAt(2);ArrayList<Integer> ids=new ArrayList<>();for(int i=0;i<titles.size();i++)if(titles.get(i).toLowerCase().contains(q.getText().toString().toLowerCase()))ids.add(i);list(ids);});}}
 void toggle(){if(player==null){play(0);return;}if(player.isPlaying())player.pause();else player.start();}
 void play(int i){if(i<0||i>=tracks.size())return;try{if(player!=null)player.release();player=MediaPlayer.create(this,tracks.get(i));if(player==null)return;current=i;player.setOnCompletionListener(p->play(i+1));player.start();now.setText("♪  "+titles.get(i));}catch(Exception e){Toast.makeText(this,"Playback failed",0).show();}}
 protected void onDestroy(){if(player!=null)player.release();super.onDestroy();}
}