package sysman.interfaces;

import sysman.Relevant.InData;
import sysman.Relevant.OutData;

public interface Proto
{
     void registerApis();
     OutData build(InData in,boolean net);

}
