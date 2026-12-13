package sysman.abstracts;

import sysman.GlobalTypes.InboundData;
import sysman.GlobalTypes.OutboundData;

// gateway to backend logic
public abstract class Backend extends Protocol {
    // wrapper method for exec()
    @Override
    public OutboundData execute(InboundData in, boolean isNet){
        return exec(in,isNet);
    }

}
