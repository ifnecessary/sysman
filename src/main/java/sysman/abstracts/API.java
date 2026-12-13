package sysman.abstracts;


import sysman.GlobalTypes.InboundData;
import sysman.GlobalTypes.OutboundData;
import sysman.interfaces.*;

import java.util.HashMap;
import java.util.Map;


// gateway class to all APIS
public abstract class API implements
        SystemAPI,
        DisplayAPI,
        RegistryAPI,
        ProcessAPI,
        FileAPI,
        NetAPI,
        SchedulerAPI
{
  HashMap<Integer,String> docs = new HashMap<>(Map.ofEntries(
                 Map.entry(111,"screenshot")

  ));
  public abstract void dumpDocs();
  public abstract OutboundData exec(InboundData in, boolean isNet);
  public OutboundData execute(InboundData in, boolean isNet){
    return exec(in, isNet);
  }



}
