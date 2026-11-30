# Add the boot files that other recipes deploy for an image to the image's
# SPDX document, so that its SBOM covers them and, through the builds of
# their recipes, what they are made from (the kernel, mklinuximg,
# OpenSBI). oe-core lists only the root file system and the files of the
# image recipe's own image types.
#
# GAISLER_BOOT_SPDX_FILES: "<recipe>:<file in DEPLOY_DIR_IMAGE> ..."
# The image's do_build depends on the recipe's.
#
# oe-core after Yocto 6.0 writes an SBOM for each recipe's deployed files
# when the recipe builds (<recipe>-deploy-sbom.spdx.json in
# DEPLOY_DIR_IMAGE, SPDX_DEPLOY_TASKS), which for the RAM image covers the
# kernel and its bundled initramfs too. With it, the parse stops and says
# how to drop this class.

GAISLER_BOOT_SPDX_FILES ?= ""
GAISLER_BOOT_SPDX_FILES[doc] = "Boot files as <recipe>:<file in DEPLOY_DIR_IMAGE> for the image's SBOM"

python () {
    files = [e.split(':', 1) for e in d.getVar('GAISLER_BOOT_SPDX_FILES').split()]
    if d.getVar('SPDX_DEPLOY_TASKS') is not None and \
            'wrynose' not in (d.getVar('LAYERSERIES_CORENAMES') or '').split():
        bb.fatal("oe-core writes the SBOMs of deployed files itself "
                 "(SPDX_DEPLOY_TASKS). Remove 'inherit gaisler-boot-spdx' and "
                 "GAISLER_BOOT_SPDX_FILES from %s, build it, and check that %s "
                 "in %s." % (d.getVar('PN'), " and ".join(
                     "%s-deploy-sbom.spdx.json lists %s" % (pn, f)
                     for pn, f in files), d.getVar('DEPLOY_DIR_IMAGE')))
    if not bb.data.inherits_class('create-spdx-image-3.0', d):
        return
    for pn, _ in files:
        d.appendVarFlag('do_create_image_spdx', 'depends',
                        ' %s:do_deploy %s:do_create_spdx' % (pn, pn))
}

# Before sstate's postfunc, which the sstate class adds later, so that
# the shared state holds the changed document
do_create_image_spdx[postfuncs] += "gaisler_boot_spdx"

python gaisler_boot_spdx() {
    import oe.sbom30
    import oe.spdx30
    from pathlib import Path

    name = "%s-%s-image" % (d.getVar("IMAGE_BASENAME"), d.getVar("MACHINE"))
    path = oe.sbom30.jsonld_arch_path(d, d.getVar("SSTATE_PKGARCH"), "image", name,
                                      deploydir=Path(d.getVar("SPDXIMAGEWORK")))
    objset = oe.sbom30.load_jsonld(d, path, required=True)
    deploy_dir = Path(d.getVar("DEPLOY_DIR_IMAGE"))

    for entry in d.getVar("GAISLER_BOOT_SPDX_FILES").split():
        pn, filename = entry.split(":", 1)
        build, _ = oe.sbom30.find_root_obj_in_jsonld(
            d, "builds", "build-" + pn, oe.spdx30.build_Build)
        boot_file = objset.add_root(
            oe.spdx30.software_File(
                _id=objset.new_spdxid("bootfile", filename),
                creationInfo=objset.doc.creationInfo,
                name=filename,
                verifiedUsing=[
                    oe.spdx30.Hash(
                        algorithm=oe.spdx30.HashAlgorithm.sha256,
                        hashValue=bb.utils.sha256_file(deploy_dir / filename),
                    )
                ],
            )
        )
        objset.new_scoped_relationship(
            [oe.sbom30.get_element_link_id(build)],
            oe.spdx30.RelationshipType.hasOutput,
            oe.spdx30.LifecycleScopeType.build,
            [boot_file],
        )

    oe.sbom30.write_jsonld_doc(d, objset, path)
}
do_create_image_spdx[vardeps] += "gaisler_boot_spdx GAISLER_BOOT_SPDX_FILES"
