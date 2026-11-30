package com.alangmanja.view;

/** Lets a view ask the main window to switch pages. */
public interface Navigator {

    void show(String pageName);

    /** Rebuild the top menu (call after login / logout). */
    void refreshHeader();
}
