package com.merible.auraplayer;
import android.app.*;
import android.os.*;
import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;
import android.view.*;
import android.widget.*;
import android.media.MediaPlayer;
import java.util.*;
public class MainActivity extends Activity {
 LinearLayout root, body; TextView now; MediaPlayer player;
 ArrayList<String> titles=new ArrayList<>(); ArrayList<Uri> tracks=new ArrayList<>();
 int current=-1; boolean paused=false;
 public void onCreate(Bundle b){super.onCreate(b); getWindow().setStatusBarColor(0xff10101e); getWindow().setNavigationBarColor(0xff10101e);
 root=new LinearLayout(this); root.setOrientation(1); root.setBackgroundColor(0xff10101e); setContentView(root);
 TextView heading=new TextView(this); heading.setText("MERIBLE  /  AURA PLAYER"); heading.setTextColor(0xff65dfff); heading.setTextSize(22); heading.setPadding(16,20,8,16); root.addView(heading);
 LinearLayout tabs=new LinearLayout(this); root.addView(tabs);
 for(String s:new String[]{"Library","Playlists","YouTube"}){Button t=new Button(this); t.setText(s); tabs.addView(t,new LinearLayout.LayoutParams(0,-2,1)); t.setOnClickListener(v->{if(s.equals("Library"))library();else if(s.equals("Playlists")) playlists();else youtube();});}
 body=new LinearLayout(this);body.setOrientation(1);root.addView(body,new LinearLayout.LayoutParams(-1,0,1));
 now=new TextView(this);now.setTextColor(0xffc79bff);now.setText("Nothing playing");root.addView(now);
 LinearLayout controls=new LinearLayout(this);root.addView(controls);
 for(String s:new String[]{"Previous","Play / Pause","Next"}){Button t=new Button(this);t.setText(s);controls.addView(t,new LinearLayout.LayoutParams(0,-2,1));t.setOnClickListener(v->{if(s.equals("Previous"))play(Math.max(0,current-1));else if(s.equals("Next"))play(current+1);else if(player!=null){if(player.isPlaying()){player.pause();paused=true;}else{player.start();paused=false;}}else play(0);});}
 if(android.os.Build.VERSION.SDK_INT>=33 && checkSelfPermission(android.Manifest.permission.READ_MEDIA_AUDIO)!=0)requestPermissions(new String[]{android.Manifest.permission.READ_MEDIA_AUDIO},1);
 else if(android.os.Build.VERSION.SDK_INT<33 && checkSelfPermission(android.Manifest.permission.READ_EXTERNAL_STORAGE)!=0)requestPermissions(new String[]{android.Manifest.permission.READ_EXTERNAL_STORAGE},1);
 else library();
 }
 public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);library();}
 void library(){body.removeAllViews();titles.clear();tracks.clear();
 Uri base=MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
 try(Cursor c=getContentResolver().query(base,new String[]{MediaStore.Audio.Media._ID,MediaStore.Audio.Media.TITLE,MediaStore.Audio.Media.ARTIST},null,null,MediaStore.Audio.Media.TITLE+" ASC")){
 if(c!=null)while(c.moveToNext()){tracks.add(ContentUris.withAppendedId(base,c.getLong(0)));titles.add(c.getString(1)+" — "+c.getString(2));}
 }catch(Exception e){Toast.makeText(this,"Allow audio permission to scan music",0).show();}
 ListView list=new ListView(this);list.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_list_item_1,titles));body.addView(list);
 list.setOnItemClickListener((a,v,i,id)->play(i));}
 void play(int i){if(i<0||i>=tracks.size())return;try{if(player!=null)player.release();player=MediaPlayer.create(this,tracks.get(i));if(player==null)return;current=i;player.setOnCompletionListener(p->play(i+1));player.start();paused=false;now.setText(titles.get(i));}catch(Exception e){Toast.makeText(this,"Playback failed",0).show();}}
 void playlists(){body.removeAllViews();TextView t=new TextView(this);t.setText("Playlists — coming in a future update");t.setTextColor(-1);body.addView(t);}
 void youtube(){body.removeAllViews();EditText q=new EditText(this);q.setHint("Search YouTube music");body.addView(q);Button b=new Button(this);b.setText("Search YouTube");body.addView(b);b.setOnClickListener(v->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.youtube.com/results?search_query="+Uri.encode(q.getText().toString()))));}catch(Exception e){Toast.makeText(this,"No browser available",0).show();}});}
 protected void onDestroy(){if(player!=null)player.release();super.onDestroy();}
}