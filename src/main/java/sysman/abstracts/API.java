package sysman.abstracts;


import sysman.GlobalTypes.InboundData;
import sysman.GlobalTypes.OutboundData;
import sysman.LocalTypes.TetraFunction;
import sysman.LocalTypes.TriFunction;
import sysman.interfaces.*;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;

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
  protected Map<Integer, Function<Boolean, OutboundData>> info_apis=new HashMap<>();
  protected Map<Integer, BiFunction<String, Boolean, OutboundData>> action_apis=new HashMap<>();
  protected Map<Integer, TriFunction<Object,Object,Object,OutboundData>> triaction_apis=new HashMap<>();
  protected Map<Integer, TetraFunction<Object,Object,Object,Object,OutboundData>> tetraaction_apis=new HashMap<>();

  public abstract OutboundData build(InboundData in, boolean isNet);
  protected abstract   void registerInfoApis();
  protected abstract   void registerActionApis();
   public void registerApis(){
        registerActionApis();
        registerInfoApis();
    }

}
