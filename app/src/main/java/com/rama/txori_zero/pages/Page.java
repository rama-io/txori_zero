package com.rama.txori_zero.pages;

public interface Page {
    void onShow();

    void onEdit();

    void onClose();

    void syncTopBar();

    void destroy();
}
