package sysman.abstracts;

import sysman.GlobalTypes.InboundData;
import sysman.GlobalTypes.OutboundData;

// gateway to backend logic
public abstract class Backend extends Protocol {

    public OutboundData execute(InboundData in, boolean isNet) {
        // API itself validates recieved data
        return dispatch(in, isNet);
    }

}
