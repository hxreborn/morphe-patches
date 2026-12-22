/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.keepa.misc.settings

import app.morphe.patcher.patch.PatchException
import app.morphe.patches.keepa.misc.Edit
import app.morphe.patches.keepa.misc.MinifiedSource
import app.morphe.patches.keepa.misc.constsCount

private val bundleImport = Regex("""^import\*as [\w$]+ from"~/package\.json";""")

internal fun insertAfterBundleImport(bundle: String, script: String): String {
    val header = bundleImport.find(bundle)
        ?: throw PatchException("bundle.mjs: the leading package.json import is missing")
    val end = header.range.last + 1
    return bundle.substring(0, end) + script + bundle.substring(end)
}

internal fun applyMenuRowEdits(chunk: String): String {
    val source = MinifiedSource(chunk, "settings chunk")
    source.bind("hxRefConst", constsCount(chunk, "SettingsComponent").toString())
    source.find("General group header const", MenuRowAnchors.GENERAL_GROUP_CONST)
    source.find("group template runtime", MenuRowAnchors.GROUP_TEMPLATE)
    source.find("region row slot", MenuRowAnchors.REGION_SLOT)
    MenuRowAnchors.edits.forEach(source::splice)
    return source.toString()
}

private object MenuRowAnchors {

    const val GENERAL_GROUP_CONST = """@{generalConst}=()=>({name:"settings.group.general"})"""

    const val GROUP_TEMPLATE =
        """const @{component}=@{i}.@{nextContext}(),@{header}=@{i}.@{reference}(47),@{row}=@{i}.@{reference}(49);""" +
            """@{i}.@{advance}();@{i}.@{property}("ngTemplateOutlet",@{header})""" +
            """("ngTemplateOutletContext",@{i}.@{pure0}(4,"""

    const val REGION_SLOT =
        """@{i}.@{element}(10,"StackLayout",11);""" +
            """@{i}.@{template}(11,SettingsComponent_ng_container_11_Template,1,0,"ng-container",9)"""

    private const val SUB_TEMPLATE =
        """const hxPatchesRow=()=>({name:"hxreborn patches",key:"hxPatches"});""" +
            """function SettingsComponent_hxRegion_Template(e,t){if(1&e){""" +
            """@{i}.@{template}(0,SettingsComponent_ng_container_11_Template,1,0,"ng-container",9);""" +
            """@{i}.@{element}(1,"StackLayout",11);""" +
            """@{i}.@{template}(2,SettingsComponent_ng_container_11_Template,1,0,"ng-container",9)}""" +
            """if(2&e){const e=@{i}.@{nextContext}(),t=@{i}.@{reference}(49);""" +
            """@{i}.@{property}("ngTemplateOutlet",t)""" +
            """("ngTemplateOutletContext",@{i}.@{pure1}(4,@{domainConst},e.localeTld));""" +
            """@{i}.@{advance}(2);@{i}.@{property}("ngTemplateOutlet",t)""" +
            """("ngTemplateOutletContext",@{i}.@{pure0}(6,hxPatchesRow))}}"""

    val edits = listOf(
        Edit(
            "region row binding",
            """@{i}.@{advance}(2);@{i}.@{property}("ngTemplateOutlet",@{mainRow})""" +
                """("ngTemplateOutletContext",@{i}.@{pure1}(47,@{domainConst},@{ctx}.localeTld))""",
            """@{i}.@{advance}(2);@{i}.@{property}("ngTemplateOutlet",hxRegion)""" +
                """("ngTemplateOutletContext",@{i}.@{pure1}(47,@{domainConst},@{ctx}.localeTld))""",
        ),
        Edit(
            "main template references",
            """@{mainRow}=@{i}.@{reference}(49),@{toggle}=@{i}.@{reference}(51);""",
            """@{mainRow}=@{i}.@{reference}(49),@{toggle}=@{i}.@{reference}(51),hxRegion=@{i}.@{reference}(53);""",
        ),
        Edit(
            "region sub-template declaration",
            """(50,SettingsComponent_ng_template_50_Template,7,13,"ng-template",null,2,@{i}.@{extractRef})""",
            """(50,SettingsComponent_ng_template_50_Template,7,13,"ng-template",null,2,@{i}.@{extractRef})""" +
                """(52,SettingsComponent_hxRegion_Template,3,7,"ng-template",null,@{hxRefConst},@{i}.@{extractRef})""",
        ),
        Edit(
            "SettingsComponent decls",
            """decls:52,vars:70,consts:[["settingsHeader",""],""",
            """decls:54,vars:70,consts:[["settingsHeader",""],""",
        ),
        Edit(
            "SettingsComponent consts end",
            """],template:function SettingsComponent_Template(""",
            """,["hxRegion",""]],template:function SettingsComponent_Template(""",
        ),
        Edit(
            "region sub-template",
            """function SettingsComponent_ng_container_11_Template(""",
            SUB_TEMPLATE + """function SettingsComponent_ng_container_11_Template(""",
        ),
        Edit(
            "menu tap case",
            """case"faq":this._navigationService.open(""",
            """case"hxPatches":globalThis.hxKeepaOpenMenu&&globalThis.hxKeepaOpenMenu();break;""" +
                """case"faq":this._navigationService.open(""",
        ),
    )
}
