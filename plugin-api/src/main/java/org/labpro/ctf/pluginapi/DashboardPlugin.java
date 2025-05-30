package org.labpro.ctf.pluginapi;

import javafx.scene.Node;
import java.util.List;

public interface DashboardPlugin {
  void initialize(HostServices host);
  String getName();
  List<Node> getUI();
  void shutdown();
}

