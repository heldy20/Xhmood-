package com.xhmood.app;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/**
 * Minimal LSPosed/Xposed entry point.
 *
 * This scaffold intentionally performs no hooks and changes no target-app,
 * device identity, framework, or security behavior. Add only authorized,
 * transparent diagnostics for apps you own or are permitted to test.
 */
public final class XposedInit implements IXposedHookLoadPackage {
    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        // Deliberately empty: compatibility/bootstrap check only.
    }
}
