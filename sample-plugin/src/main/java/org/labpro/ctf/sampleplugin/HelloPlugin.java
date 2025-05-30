package org.labpro.ctf.sampleplugin;

import org.labpro.ctf.pluginapi.DashboardPlugin;
import org.labpro.ctf.pluginapi.HostServices;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.Node;
import java.util.List;

public class HelloPlugin implements DashboardPlugin {
  private HostServices host;
  @Override public void initialize(HostServices h) { host = h; host.log("HelloPlugin up"); }
  @Override public String getName() { return "Hello Plugin"; }
  @Override public List<Node> getUI() {
    return List.of(new HBox(new Label("Greetings from plugin!")));
  }
  @Override public void shutdown() { host.log("Goodbye!"); }
}

