package ru.vovan20.life;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceError;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

public class MainActivity extends Activity {
    private static final String HOME = "https://bot.nedogon-polya.ru/modbot/mini/native/";
    private WebView web;
    private FrameLayout content;
    private View video;
    private WebChromeClient.CustomViewCallback videoCallback;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(20, 17, 30));
        getWindow().setNavigationBarColor(Color.rgb(20, 17, 30));
        content = new FrameLayout(this);
        content.setBackgroundColor(Color.rgb(20, 17, 30));
        web = new WebView(this);
        web.setBackgroundColor(Color.rgb(20, 17, 30));
        content.addView(web, new FrameLayout.LayoutParams(-1, -1));
        setContentView(content);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setAllowFileAccess(false);
        web.getSettings().setAllowContentAccess(false);
        web.getSettings().setMixedContentMode(android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        web.getSettings().setSupportMultipleWindows(false);
        web.getSettings().setMediaPlaybackRequiresUserGesture(true);
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, true);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                if (!request.isForMainFrame()) return false;
                return navigate(request.getUrl());
            }
            @Override public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) view.loadDataWithBaseURL(HOME,
                    "<!doctype html><meta name='viewport' content='width=device-width,initial-scale=1'><body style='background:#14111e;color:white;font:18px system-ui;padding:24px'><h2>Нет соединения</h2><p>Проверь интернет и VPN.</p><a style='color:#b9a0ff' href='"+HOME+"'>Повторить</a></body>",
                    "text/html", "UTF-8", null);
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public void onShowCustomView(View view, CustomViewCallback callback) {
                if(video != null){callback.onCustomViewHidden();return;}
                video=view;videoCallback=callback;web.setVisibility(View.GONE);
                content.addView(view,new FrameLayout.LayoutParams(-1,-1));
                getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
            }
            @Override public void onHideCustomView(){hideVideo();}
        });
        web.setDownloadListener((url,userAgent,contentDisposition,mimeType,contentLength)->openExternal(Uri.parse(url)));
        if(state==null||web.restoreState(state)==null)web.loadUrl(HOME);
    }
    private boolean navigate(Uri uri){
        if("https".equals(uri.getScheme())&&"bot.nedogon-polya.ru".equals(uri.getHost()))return false;
        if("https".equals(uri.getScheme())||"tg".equals(uri.getScheme()))openExternal(uri);
        return true;
    }
    private void openExternal(Uri uri){
        if(!"https".equals(uri.getScheme())&&!"tg".equals(uri.getScheme()))return;
        try{startActivity(new Intent(Intent.ACTION_VIEW,uri));}
        catch(Exception ignored){new AlertDialog.Builder(this).setMessage("Не найдено приложение для открытия ссылки.").setPositiveButton("OK",null).show();}
    }
    private void hideVideo(){
        if(video==null)return;content.removeView(video);video=null;
        web.setVisibility(View.VISIBLE);getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        if(videoCallback!=null){videoCallback.onCustomViewHidden();videoCallback=null;}
    }
    @Override public void onBackPressed(){
        if(video!=null){hideVideo();return;}
        if(web.canGoBack()){web.goBack();return;}
        new AlertDialog.Builder(this).setMessage("Закрыть Nedogon?").setNegativeButton("Отмена",null).setPositiveButton("Закрыть",(d,w)->finish()).show();
    }
    @Override protected void onSaveInstanceState(Bundle out){super.onSaveInstanceState(out);web.saveState(out);}
    @Override protected void onResume(){super.onResume();if(web!=null)web.onResume();}
    @Override protected void onPause(){if(web!=null)web.onPause();super.onPause();}
    @Override protected void onDestroy(){if(web!=null){content.removeView(web);web.destroy();}super.onDestroy();}
}
