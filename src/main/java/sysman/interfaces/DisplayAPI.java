package sysman.interfaces;

import sysman.GlobalTypes.InboundData;
import sysman.GlobalTypes.OutboundData;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;



public interface DisplayAPI {
     default OutboundData screenshot(InboundData in, Boolean isNet){
         Rectangle rect = new Rectangle();
         rect.height=Toolkit.getDefaultToolkit().getScreenSize().height;
         rect.width=Toolkit.getDefaultToolkit().getScreenSize().width;
         try {
             Robot robot = new Robot();
            BufferedImage scrshot= robot.createScreenCapture(rect);
            if(!isNet) {
                String imageName = "screenshot_" + System.currentTimeMillis() + ".png";
                File file = new File(imageName);
                ImageIO.write(scrshot, "png", file);
                System.out.println("Screenshot has been saved to " + imageName);
                return new OutboundData();
            }else{
                OutboundData data= new OutboundData();
                try{
                    data.init(scrshot);
                }catch(IOException ignored){}
                return data;
            }

         } catch (AWTException | IOException e) {
             if(!isNet) {
                 System.out.println("Unable to save screenshot");
                 return null;
             }
             else {
                 return new OutboundData();
             }
         }
    }



}
