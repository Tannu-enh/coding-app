package com.evoker.codingapp;
import android.app.Activity;
import android.content.*;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.*;
import android.widget.Toast;
public class MainActivity extends Activity {
  private WebView web; private ValueCallback<Uri[]> fileCb;
  public class Bridge { @JavascriptInterface public void copy(String t){
    ClipboardManager c=(ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
    c.setPrimaryClip(ClipData.newPlainText("code",t)); } }
  @Override protected void onCreate(Bundle b){ super.onCreate(b);
    web=new WebView(this); setContentView(web);
    WebSettings s=web.getSettings();
    s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true);
    s.setDatabaseEnabled(true); s.setAllowFileAccess(true);
    s.setMediaPlaybackRequiresUserGesture(false);
    web.addJavascriptInterface(new Bridge(),"AndroidBridge");
    web.setWebChromeClient(new WebChromeClient(){
      @Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams p){
        fileCb=cb; Intent i=p.createIntent();
        try{ startActivityForResult(i,42); }catch(Exception e){ fileCb=null; return false; }
        return true; }
      @Override public boolean onJsAlert(WebView v,String u,String m,JsResult r){
        new android.app.AlertDialog.Builder(MainActivity.this).setMessage(m)
          .setPositiveButton("OK",(d,w)->r.confirm()).setOnCancelListener(d->r.cancel()).show();
        return true; }
      @Override public boolean onJsConfirm(WebView v,String u,String m,JsResult r){
        new android.app.AlertDialog.Builder(MainActivity.this).setMessage(m)
          .setPositiveButton("OK",(d,w)->r.confirm())
          .setNegativeButton("Cancel",(d,w)->r.cancel()).show();
        return true; }
      @Override public boolean onJsPrompt(WebView v,String u,String m,String def,JsPromptResult r){
        android.widget.EditText et=new android.widget.EditText(MainActivity.this); et.setText(def);
        new android.app.AlertDialog.Builder(MainActivity.this).setMessage(m).setView(et)
          .setPositiveButton("OK",(d,w)->r.confirm(et.getText().toString()))
          .setNegativeButton("Cancel",(d,w)->r.cancel()).show();
        return true; }
    });
    web.setWebViewClient(new WebViewClient(){
      @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest req){
        String url=req.getUrl().toString();
        if(url.startsWith("file:///android_asset")) return false;
        try{ startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url))); }
        catch(Exception e){ Toast.makeText(MainActivity.this,"No browser found",Toast.LENGTH_SHORT).show(); }
        return true; }
    });
    web.loadUrl("file:///android_asset/index.html");
  }
  @Override protected void onActivityResult(int req,int res,Intent data){
    if(req==42&&fileCb!=null){
      fileCb.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(res,data));
      fileCb=null; }
    super.onActivityResult(req,res,data); }
  @Override public void onBackPressed(){
    web.evaluateJavascript(
      "if(!document.getElementById('edit').classList.contains('hidden')){document.getElementById('back').click();'edit'}else{'home'}",
      v->{ if(v!=null&&v.contains("home")) finish(); }); }
}
