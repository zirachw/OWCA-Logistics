package org.labpro.ctf.gui;

import org.labpro.ctf.pluginapi.HostServices;

public class HostServicesImpl implements HostServices {
    public HostServicesImpl() {}

    @Override
    public void log(String msg) {
        System.out.println("[PLUGIN] " + msg);
    }
}
