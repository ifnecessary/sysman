package sysman.abstracts;


import sysman.GlobalTypes.InboundData;
import sysman.GlobalTypes.OutboundData;
import sysman.interfaces.*;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;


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
    HashMap<Integer, BiFunction<InboundData,Boolean,OutboundData>> apis = new HashMap<>(Map.ofEntries(
        Map.entry(111,this::screenshot),
        Map.entry(119,this::sysInfo),
        Map.entry(125,this::sysClipboard),
        Map.entry(117,this::dumpProcesses),
        Map.entry(159,this::scan),
        Map.entry(303,this::terminateProcess),
        Map.entry(308,this::createProcess),
        Map.entry(350,this::createFile),
        Map.entry(351,this::readFile),
        Map.entry(352,this::getFileHash),
        Map.entry(372,this::scheduleProcess)

            //  fix ths
    ));

  HashMap<Integer, String> docs = new HashMap<>(Map.ofEntries(
          Map.entry(111, "Take a screenshot of the screen"),
          Map.entry(117, "Get a list of running processes"),
          Map.entry(119, "Retrieve system information"),
          Map.entry(125, "Read the system clipboard contents"),
          Map.entry(159, "Scan the system"),
          Map.entry(303, "Terminate a running process"),
          Map.entry(308, "Start a new process"),
          Map.entry(350, "Create a new file"),
          Map.entry(351, "Read the contents of a file"),
          Map.entry(352, "Calculate the hash of a file"),
          Map.entry(372, "Schedule a process to run after a specified delay")
  ));
  public abstract void dumpDocs();
  public abstract OutboundData dispatch(InboundData in, boolean isNet);
  public OutboundData execute(InboundData in, boolean isNet){
    return dispatch(in, isNet);
  }



}
