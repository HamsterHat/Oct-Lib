package octlib;

import arc.Events;
import octlib.expand.blocks.energy.*;
import octlib.expand.entities.bullets.*;
import octlib.expand.entities.units.UnderwaterUnitType;
import mindustry.game.EventType;
import mindustry.mod.*;
import octlib.expand.ui.*;
import octlib.expand.blocks.campaign.RocketControlCenter;
import octlib.expand.blocks.campaign.RocketLaunchPad;
import octlib.expand.blocks.effect.*;
import octlib.expand.draw.*;
import octlib.expand.entities.abilities.*;
import octlib.expand.blocks.defence.*;
import octlib.expand.entities.status.*;
import octlib.content.*;
import octlib.expand.blocks.distribution.*;
import octlib.expand.blocks.lore.*;
import octlib.expand.entities.effects.*;

import static arc.Core.app;

public class OctLib extends Mod{
    public static RocketLaunchDialog rocketLaunch;

    public OctLib(){
        /*Events.on(EventType.FileTreeInitEvent.class, e ->
                app.post(OctLibShaders::load)
        );*/
        ClassMap.classes.put("TempGenerator", TempGenerator.class);
        ClassMap.classes.put("BlackHoleBulletType", BlackHoleBulletType.class);
        ClassMap.classes.put("AdvancedArtilleryBulletType", AdvancedArtilleryBulletType.class);
        ClassMap.classes.put("QuantumReactor", QuantumReactor.class);
        ClassMap.classes.put("UnderwaterUnitType", UnderwaterUnitType.class);
        ClassMap.classes.put("RocketControlCenter", RocketControlCenter.class);
        ClassMap.classes.put("RocketLaunchPad", RocketLaunchPad.class);
        ClassMap.classes.put("BombBlock", BombBlock.class);
        ClassMap.classes.put("DrawNormalTurret", DrawNormalTurret.class);
        ClassMap.classes.put("FuelAbility", FuelAbility.class);
        ClassMap.classes.put("InfinityAbility", InfinityAbility.class);
        ClassMap.classes.put("ModeTurret", ModeTurret.class);
        ClassMap.classes.put("OverheatTurret", OverheatTurret.class);
        ClassMap.classes.put("SharingWall", SharingWall.class);
        ClassMap.classes.put("LoweringWall", LoweringWall.class);
        ClassMap.classes.put("StructuredWall", StructuredWall.class);
        ClassMap.classes.put("SharingConveyor", SharingConveyor.class);
        ClassMap.classes.put("NoteBlock", NoteBlock.class);
        ClassMap.classes.put("SoundplayBlock", SoundplayBlock.class);
        ClassMap.classes.put("FramesEffect", FramesEffect.class);
        ClassMap.classes.put("CodeNote", CodeNote.class);
        ClassMap.classes.put("GlitchedNote", GlitchedNote.class);

    }

    /*@Override
    public void init(){
        super.init();
        CustomStyles.load();
    }*/

    @Override
    public void loadContent(){
        // OctLibLogic.init();
        OctoStatuses.load();
    }
}
