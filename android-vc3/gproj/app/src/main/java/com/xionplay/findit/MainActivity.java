package com.xionplay.findit;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.android.billingclient.api.AcknowledgePurchaseParams;
import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingClientStateListener;
import com.android.billingclient.api.BillingFlowParams;
import com.android.billingclient.api.BillingResult;
import com.android.billingclient.api.ConsumeParams;
import com.android.billingclient.api.ProductDetails;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.PurchasesUpdatedListener;
import com.android.billingclient.api.QueryProductDetailsParams;
import com.android.billingclient.api.QueryPurchasesParams;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;
import com.google.android.ump.ConsentInformation;
import com.google.android.ump.ConsentRequestParameters;
import com.google.android.ump.UserMessagingPlatform;
import com.yandex.mobile.ads.banner.BannerAdEventListener;
import com.yandex.mobile.ads.banner.BannerAdSize;
import com.yandex.mobile.ads.banner.BannerAdView;
import com.yandex.mobile.ads.common.AdError;
import com.yandex.mobile.ads.common.AdRequest;
import com.yandex.mobile.ads.common.AdRequestError;
import com.yandex.mobile.ads.common.ImpressionData;
import com.yandex.mobile.ads.common.YandexAds;
import com.yandex.mobile.ads.interstitial.InterstitialAdEventListener;
import com.yandex.mobile.ads.interstitial.InterstitialAdLoadListener;
import com.yandex.mobile.ads.interstitial.InterstitialAdLoader;
import com.yandex.mobile.ads.rewarded.Reward;
import com.yandex.mobile.ads.rewarded.RewardedAdEventListener;
import com.yandex.mobile.ads.rewarded.RewardedAdLoadListener;
import com.yandex.mobile.ads.rewarded.RewardedAdLoader;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity implements PurchasesUpdatedListener {
    private static final String PREFS = "findit_prefs";
    private static final String KEY_NO_ADS = "no_ads";
    private static final String KEY_HINTS = "hints";
    private static final String SKU_NO_ADS = "remove_ads";
    private static final String SKU_HINT_PACK = "hint_pack_5";
    private static final String SKU_HINT_PACK_20 = "hint_pack_20";

    private final Handler main = new Handler(Looper.getMainLooper());
    private WebView web;
    private FrameLayout bannerContainer;
    private SharedPreferences prefs;

    private boolean useYandex;
    private boolean adsInitialized;
    private boolean noAdsOwned;
    private int savedHints;
    private int stageEndCount;
    private long lastInterShownAt;
    private String pendingRewardType = "";

    // AdMob
    private AdView admobBanner;
    private com.google.android.gms.ads.interstitial.InterstitialAd admobInter;
    private com.google.android.gms.ads.rewarded.RewardedAd admobRewarded;

    // Yandex
    private BannerAdView yandexBanner;
    private InterstitialAdLoader yandexInterLoader;
    private com.yandex.mobile.ads.interstitial.InterstitialAd yandexInter;
    private RewardedAdLoader yandexRewardedLoader;
    private com.yandex.mobile.ads.rewarded.RewardedAd yandexRewarded;

    // Billing
    private BillingClient billing;
    private boolean billingReady;
    private ProductDetails noAdsProduct;
    private ProductDetails hintPackProduct;
    private ProductDetails hintPack20Product;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        noAdsOwned = prefs.getBoolean(KEY_NO_ADS, false);
        savedHints = prefs.getInt(KEY_HINTS, 0);
        useYandex = AdRegionDetector.isYandexRegion(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0e1a26"));

        web = new WebView(this);
        web.setBackgroundColor(Color.parseColor("#0a141f"));
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(false);
        s.setMediaPlaybackRequiresUserGesture(false);
        web.addJavascriptInterface(new Bridge(), "FindItNative");
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                String u = r.getUrl().toString();
                if (u.startsWith("file:///android_asset/")) return false;
                try {
                    Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(u));
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(i);
                } catch (Exception ignored) {}
                return true;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                pushIapState();
            }
        });

        LinearLayout.LayoutParams webLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        root.addView(web, webLp);

        bannerContainer = new FrameLayout(this);
        bannerContainer.setBackgroundColor(Color.parseColor("#0a141f"));
        bannerContainer.setVisibility(View.GONE);
        LinearLayout.LayoutParams banLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        root.addView(bannerContainer, banLp);

        setContentView(root);
        if (b == null) web.loadUrl("file:///android_asset/index.html");
        else web.restoreState(b);
        immersive();

        initBilling();
        initAds();
    }

    private void initAds() {
        if (useYandex) {
            YandexAds.setUserConsent(true);
            YandexAds.setAgeRestricted(false);
            YandexAds.setLocationTracking(false);
            YandexAds.initialize(this, () -> main.post(this::onAdsReady));
        } else {
            ConsentInformation ci = UserMessagingPlatform.getConsentInformation(this);
            ConsentRequestParameters params = new ConsentRequestParameters.Builder().build();
            ci.requestConsentInfoUpdate(this, params, () -> {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(this, err -> {
                    if (ci.canRequestAds()) startAdMob();
                });
            }, err -> startAdMob());
            if (ci.canRequestAds()) startAdMob();
        }
    }

    private void startAdMob() {
        if (adsInitialized) return;
        adsInitialized = true;
        com.google.android.gms.ads.MobileAds.initialize(this, status -> main.post(this::onAdsReady));
    }

    private void onAdsReady() {
        adsInitialized = true;
        if (!noAdsOwned) {
            loadInterstitial();
        }
        loadRewarded();
    }

    private int bannerWidthDp() {
        DisplayMetrics dm = getResources().getDisplayMetrics();
        return Math.max(320, Math.round(dm.widthPixels / dm.density));
    }

    private void loadBanner() {
        if (noAdsOwned) {
            hideBanner();
            return;
        }
        bannerContainer.removeAllViews();
        if (useYandex) {
            yandexBanner = new BannerAdView(this);
            yandexBanner.setAdSize(BannerAdSize.sticky(this, bannerWidthDp()));
            yandexBanner.setBannerAdEventListener(new BannerAdEventListener() {
                @Override public void onAdLoaded() {
                    bannerContainer.setVisibility(View.VISIBLE);
                    bannerContainer.post(() -> pushBannerHeight(bannerContainer.getHeight()));
                }
                @Override public void onAdFailedToLoad(@NonNull AdRequestError error) { hideBanner(); }
                @Override public void onAdClicked() {}
                @Override public void onImpression(@Nullable ImpressionData data) {}
            });
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
            bannerContainer.addView(yandexBanner, lp);
            yandexBanner.loadAd(new AdRequest.Builder(getString(R.string.yandex_banner_id)).build());
        } else {
            admobBanner = new AdView(this);
            admobBanner.setAdUnitId(getString(R.string.admob_banner_id));
            admobBanner.setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(this, bannerWidthDp()));
            admobBanner.setAdListener(new AdListener() {
                @Override public void onAdLoaded() {
                    bannerContainer.setVisibility(View.VISIBLE);
                    bannerContainer.post(() -> pushBannerHeight(bannerContainer.getHeight()));
                }
                @Override public void onAdFailedToLoad(@NonNull LoadAdError e) { hideBanner(); }
            });
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
            bannerContainer.addView(admobBanner, lp);
            admobBanner.loadAd(new com.google.android.gms.ads.AdRequest.Builder().build());
        }
    }

    private void hideBanner() {
        bannerContainer.setVisibility(View.GONE);
        pushBannerHeight(0);
    }

    private void loadInterstitial() {
        if (noAdsOwned) return;
        if (useYandex) {
            if (yandexInterLoader == null) yandexInterLoader = new InterstitialAdLoader(this);
            yandexInterLoader.loadAd(
                    new AdRequest.Builder(getString(R.string.yandex_interstitial_id)).build(),
                    new InterstitialAdLoadListener() {
                        @Override public void onAdLoaded(@NonNull com.yandex.mobile.ads.interstitial.InterstitialAd ad) {
                            yandexInter = ad;
                        }
                        @Override public void onAdFailedToLoad(@NonNull AdRequestError error) { yandexInter = null; }
                    });
        } else {
            com.google.android.gms.ads.interstitial.InterstitialAd.load(
                    this, getString(R.string.admob_interstitial_id),
                    new com.google.android.gms.ads.AdRequest.Builder().build(),
                    new InterstitialAdLoadCallback() {
                        @Override public void onAdLoaded(@NonNull com.google.android.gms.ads.interstitial.InterstitialAd ad) {
                            admobInter = ad;
                        }
                        @Override public void onAdFailedToLoad(@NonNull LoadAdError e) { admobInter = null; }
                    });
        }
    }

    private void loadRewarded() {
        if (useYandex) {
            if (yandexRewardedLoader == null) yandexRewardedLoader = new RewardedAdLoader(this);
            yandexRewardedLoader.loadAd(
                    new AdRequest.Builder(getString(R.string.yandex_rewarded_id)).build(),
                    new RewardedAdLoadListener() {
                        @Override public void onAdLoaded(@NonNull com.yandex.mobile.ads.rewarded.RewardedAd ad) {
                            yandexRewarded = ad;
                        }
                        @Override public void onAdFailedToLoad(@NonNull AdRequestError error) { yandexRewarded = null; }
                    });
        } else {
            com.google.android.gms.ads.rewarded.RewardedAd.load(
                    this, getString(R.string.admob_rewarded_id),
                    new com.google.android.gms.ads.AdRequest.Builder().build(),
                    new RewardedAdLoadCallback() {
                        @Override public void onAdLoaded(@NonNull com.google.android.gms.ads.rewarded.RewardedAd ad) {
                            admobRewarded = ad;
                        }
                        @Override public void onAdFailedToLoad(@NonNull LoadAdError e) { admobRewarded = null; }
                    });
        }
    }

    private void maybeShowInterstitial() {
        if (noAdsOwned) return;
        stageEndCount++;
        if (stageEndCount <= 2) return;

        if (useYandex && yandexInter != null) {
            com.yandex.mobile.ads.interstitial.InterstitialAd ad = yandexInter;
            yandexInter = null;
            ad.setAdEventListener(new InterstitialAdEventListener() {
                @Override public void onAdShown() { lastInterShownAt = System.currentTimeMillis(); }
                @Override public void onAdFailedToShow(@NonNull AdError e) { loadInterstitial(); }
                @Override public void onAdDismissed() { loadInterstitial(); }
                @Override public void onAdClicked() {}
                @Override public void onAdImpression(@Nullable ImpressionData d) {}
            });
            ad.show(this);
        } else if (!useYandex && admobInter != null) {
            com.google.android.gms.ads.interstitial.InterstitialAd ad = admobInter;
            admobInter = null;
            ad.setFullScreenContentCallback(new FullScreenContentCallback() {
                @Override public void onAdShowedFullScreenContent() { lastInterShownAt = System.currentTimeMillis(); }
                @Override public void onAdDismissedFullScreenContent() { loadInterstitial(); }
                @Override public void onAdFailedToShowFullScreenContent(@NonNull com.google.android.gms.ads.AdError e) { loadInterstitial(); }
            });
            ad.show(this);
        } else {
            loadInterstitial();
        }
    }

    private void showRewarded(String type) {
        pendingRewardType = type;
        if (useYandex && yandexRewarded != null) {
            com.yandex.mobile.ads.rewarded.RewardedAd ad = yandexRewarded;
            yandexRewarded = null;
            final boolean[] earned = {false};
            ad.setAdEventListener(new RewardedAdEventListener() {
                @Override public void onRewarded(@NonNull Reward reward) { earned[0] = true; }
                @Override public void onAdDismissed() {
                    if (earned[0]) grantReward(pendingRewardType);
                    loadRewarded();
                }
                @Override public void onAdFailedToShow(@NonNull AdError e) {
                    sendJsEvent("adNotReady", "null");
                    loadRewarded();
                }
                @Override public void onAdShown() {}
                @Override public void onAdClicked() {}
                @Override public void onAdImpression(@Nullable ImpressionData d) {}
            });
            ad.show(this);
        } else if (!useYandex && admobRewarded != null) {
            com.google.android.gms.ads.rewarded.RewardedAd ad = admobRewarded;
            admobRewarded = null;
            final boolean[] earned = {false};
            ad.setFullScreenContentCallback(new FullScreenContentCallback() {
                @Override public void onAdDismissedFullScreenContent() {
                    if (earned[0]) grantReward(pendingRewardType);
                    loadRewarded();
                }
                @Override public void onAdFailedToShowFullScreenContent(@NonNull com.google.android.gms.ads.AdError e) {
                    sendJsEvent("adNotReady", "null");
                    loadRewarded();
                }
            });
            ad.show(this, rewardItem -> earned[0] = true);
        } else {
            sendJsEvent("adNotReady", "null");
            loadRewarded();
        }
    }

    private void grantReward(String type) {
        if ("hint".equals(type)) sendJsEvent("rewardHint", "null");
        else if ("revive".equals(type)) sendJsEvent("rewardRevive", "null");
    }

    private void initBilling() {
        billing = BillingClient.newBuilder(this)
                .setListener(this)
                .enablePendingPurchases()
                .build();
        billing.startConnection(new BillingClientStateListener() {
            @Override public void onBillingSetupFinished(@NonNull BillingResult res) {
                if (res.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                    billingReady = true;
                    queryProducts();
                    queryOwnedPurchases();
                } else {
                    billingReady = false;
                    main.post(() -> pushIapState());
                }
            }
            @Override public void onBillingServiceDisconnected() { billingReady = false; }
        });
    }

    private void queryProducts() {
        List<QueryProductDetailsParams.Product> list = new ArrayList<>();
        list.add(QueryProductDetailsParams.Product.newBuilder()
                .setProductId(SKU_NO_ADS).setProductType(BillingClient.ProductType.INAPP).build());
        list.add(QueryProductDetailsParams.Product.newBuilder()
                .setProductId(SKU_HINT_PACK).setProductType(BillingClient.ProductType.INAPP).build());
        list.add(QueryProductDetailsParams.Product.newBuilder()
                .setProductId(SKU_HINT_PACK_20).setProductType(BillingClient.ProductType.INAPP).build());
        billing.queryProductDetailsAsync(
                QueryProductDetailsParams.newBuilder().setProductList(list).build(),
                (res, details) -> {
                    if (res.getResponseCode() == BillingClient.BillingResponseCode.OK && details != null) {
                        for (ProductDetails pd : details) {
                            if (SKU_NO_ADS.equals(pd.getProductId())) noAdsProduct = pd;
                            else if (SKU_HINT_PACK.equals(pd.getProductId())) hintPackProduct = pd;
                            else if (SKU_HINT_PACK_20.equals(pd.getProductId())) hintPack20Product = pd;
                        }
                    }
                    main.post(this::pushIapState);
                });
    }

    private void queryOwnedPurchases() {
        billing.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build(),
                (res, purchases) -> {
                    if (res.getResponseCode() == BillingClient.BillingResponseCode.OK && purchases != null) {
                        for (Purchase p : purchases) handlePurchase(p);
                    }
                    main.post(this::pushIapState);
                });
    }

    @Override
    public void onPurchasesUpdated(@NonNull BillingResult res, @Nullable List<Purchase> purchases) {
        if (res.getResponseCode() == BillingClient.BillingResponseCode.OK && purchases != null) {
            for (Purchase p : purchases) handlePurchase(p);
        }
    }

    private void handlePurchase(Purchase p) {
        if (p.getPurchaseState() != Purchase.PurchaseState.PURCHASED) return;
        for (String id : p.getProducts()) {
            if (SKU_NO_ADS.equals(id)) {
                boolean firstGrant = !noAdsOwned;
                noAdsOwned = true;
                if (firstGrant) {
                    savedHints += 3;
                    prefs.edit().putBoolean(KEY_NO_ADS, true).putInt(KEY_HINTS, savedHints).apply();
                } else {
                    prefs.edit().putBoolean(KEY_NO_ADS, true).apply();
                }
                main.post(this::hideBanner);
                if (!p.isAcknowledged()) {
                    billing.acknowledgePurchase(
                            AcknowledgePurchaseParams.newBuilder().setPurchaseToken(p.getPurchaseToken()).build(),
                            r -> {});
                }
            } else if (SKU_HINT_PACK.equals(id)) {
                billing.consumeAsync(
                        ConsumeParams.newBuilder().setPurchaseToken(p.getPurchaseToken()).build(),
                        (r, token) -> {
                            if (r.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                                savedHints += 5;
                                prefs.edit().putInt(KEY_HINTS, savedHints).apply();
                                main.post(this::pushIapState);
                            }
                        });
            } else if (SKU_HINT_PACK_20.equals(id)) {
                billing.consumeAsync(
                        ConsumeParams.newBuilder().setPurchaseToken(p.getPurchaseToken()).build(),
                        (r, token) -> {
                            if (r.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                                savedHints += 20;
                                prefs.edit().putInt(KEY_HINTS, savedHints).apply();
                                main.post(this::pushIapState);
                            }
                        });
            }
        }
        main.post(this::pushIapState);
    }

    private void launchPurchase(ProductDetails pd) {
        if (!billingReady || pd == null) return;
        List<BillingFlowParams.ProductDetailsParams> params = new ArrayList<>();
        params.add(BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(pd).build());
        billing.launchBillingFlow(this, BillingFlowParams.newBuilder().setProductDetailsParamsList(params).build());
    }

    private void pushBannerHeight(int px) {
        float dp = px / getResources().getDisplayMetrics().density;
        sendJsEvent("bannerHeight", String.valueOf(Math.round(dp)));
    }

    private void pushIapState() {
        try {
            JSONObject o = new JSONObject();
            o.put("noAds", noAdsOwned);
            o.put("hints", savedHints);
            o.put("billingReady", billingReady);
            String p1 = noAdsProduct != null && noAdsProduct.getOneTimePurchaseOfferDetails() != null
                    ? noAdsProduct.getOneTimePurchaseOfferDetails().getFormattedPrice() : "";
            String p2 = hintPackProduct != null && hintPackProduct.getOneTimePurchaseOfferDetails() != null
                    ? hintPackProduct.getOneTimePurchaseOfferDetails().getFormattedPrice() : "";
            String p3 = hintPack20Product != null && hintPack20Product.getOneTimePurchaseOfferDetails() != null
                    ? hintPack20Product.getOneTimePurchaseOfferDetails().getFormattedPrice() : "";
            o.put("noAdsPrice", p1);
            o.put("hintsPrice", p2);
            o.put("hints20Price", p3);
            sendJsEvent("iapState", o.toString());
        } catch (Exception ignored) {}
    }

    private void sendJsEvent(String ev, String jsonPayload) {
        main.post(() -> web.evaluateJavascript(
                "window.FINDIT_ON_EVENT && window.FINDIT_ON_EVENT('" + ev + "'," + jsonPayload + ")", null));
    }

    private class Bridge {
        @JavascriptInterface public void onStageEnd() { main.post(MainActivity.this::maybeShowInterstitial); }
        @JavascriptInterface public void requestHintAd() { main.post(() -> showRewarded("hint")); }
        @JavascriptInterface public void requestRevive() { main.post(() -> showRewarded("revive")); }
        @JavascriptInterface public void useHint() {
            if (savedHints > 0) {
                savedHints--;
                prefs.edit().putInt(KEY_HINTS, savedHints).apply();
            }
        }
        @JavascriptInterface public void buyNoAds() { main.post(() -> launchPurchase(noAdsProduct)); }
        @JavascriptInterface public void buyHintPack() { main.post(() -> launchPurchase(hintPackProduct)); }
        @JavascriptInterface public void buyHintPack20() { main.post(() -> launchPurchase(hintPack20Product)); }
        @JavascriptInterface public void restorePurchases() { main.post(MainActivity.this::queryOwnedPurchases); }
    }

    private void immersive() {
        Window w = getWindow();
        w.setDecorFitsSystemWindows(false);
        WindowInsetsController c = w.getInsetsController();
        if (c != null) {
            c.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
            c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
        }
    }

    @Override public void onWindowFocusChanged(boolean f) { super.onWindowFocusChanged(f); if (f) immersive(); }
    @Override protected void onSaveInstanceState(Bundle o) { super.onSaveInstanceState(o); web.saveState(o); }
    @Override protected void onPause() { super.onPause(); if (admobBanner != null) admobBanner.pause(); web.onPause(); }
    @Override protected void onResume() { super.onResume(); web.onResume(); if (admobBanner != null) admobBanner.resume(); }
    @Override protected void onDestroy() { if (admobBanner != null) admobBanner.destroy(); if (yandexBanner != null) yandexBanner.destroy(); if (billing != null) billing.endConnection(); super.onDestroy(); }

    @Override
    public void onBackPressed() {
        web.evaluateJavascript("(function(){try{return window.__back?window.__back():false}catch(e){return false}})()", v -> {
            if (!"true".equals(v)) finish();
        });
    }
}
