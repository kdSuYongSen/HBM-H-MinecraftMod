package com.hbm.render.loader;

import java.util.List;
import net.minecraftforge.client.model.IModelCustom;

public interface IModelCustomNamed extends IModelCustom {
   List<String> getPartNames();
}
