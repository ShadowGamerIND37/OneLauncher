package org.tg.tgpolyplus

import org.tg.tgpolyplus.client.TGPolyPlusSentry
import org.tg.tgpolyplus.compat.ModConfigDefaults

//? if fabric || ornithe {
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint
//?}

class TGPolyPlusPreLaunch
//? if fabric || ornithe {
    : PreLaunchEntrypoint
//?}
{

    //? if fabric || ornithe {
    override
    //?}
    fun onPreLaunch() {
        TGPolyPlusSentry.markGameThread()
        TGPolyPlusSentry.initialize()
        ModConfigDefaults.apply()
    }

}
