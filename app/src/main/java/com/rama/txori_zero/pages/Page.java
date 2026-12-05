package com.rama.txori_zero.pages;

import com.rama.txori_zero.activities.Main;

public abstract class Page {
    protected final Main host;

    Page(Main host) {
        this.host = host;
    }

    public void onShow() {
        syncTopBar();
    }

    public void onEdit() {
    }

    public void onClose() {
    }

    public void syncTopBar() {
        host.setTopBar(false, false);
    }

    public void destroy() {
    }
}
