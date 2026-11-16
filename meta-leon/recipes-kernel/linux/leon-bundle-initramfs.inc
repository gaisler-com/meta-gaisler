# Bundle the initramfs into vmlinux while it is still gzip-compressed.
#
# oe-core's copy_initramfs() decompresses the cpio before handing it to
# CONFIG_INITRAMFS_SOURCE, which inflates vmlinux by the full uncompressed
# rootfs size. On LEON the vmlinux is wrapped into a RAM image and pushed over
# a debug link, so that size increase is expensive.
#
# Both functions are verbatim copies of oe-core's kernel.bbclass with the
# ".cpio" paths changed to ".cpio.gz" -- re-sync them when kernel.bbclass
# changes.

copy_initramfs:leon() {
	echo "Copying initramfs into ./usr ..."
	# In case the directory is not created yet from the first pass compile:
	mkdir -p ${B}/usr
	# Find and use the first initramfs image archive type we find
	rm -f ${B}/usr/${INITRAMFS_IMAGE_NAME}.cpio.gz
	if [ -e "${INITRAMFS_DEPLOY_DIR_IMAGE}/${INITRAMFS_IMAGE_NAME}.cpio.gz" ]; then
		cp ${INITRAMFS_DEPLOY_DIR_IMAGE}/${INITRAMFS_IMAGE_NAME}.cpio.gz ${B}/usr/.
	fi
	# Verify that the above loop found a initramfs, fail otherwise
	[ -f ${B}/usr/${INITRAMFS_IMAGE_NAME}.cpio.gz ] && echo "Finished copy of initramfs into ./usr" || die "Could not find ${INITRAMFS_DEPLOY_DIR_IMAGE}/${INITRAMFS_IMAGE_NAME}.cpio.gz for bundling; INITRAMFS_IMAGE_NAME might be wrong."
}

do_bundle_initramfs:leon () {
	echo "Creating a kernel image with a bundled initramfs..."
	copy_initramfs
	# Backing up kernel image relies on its type(regular file or symbolic link)
	tmp_path=""
	for imageType in ${KERNEL_IMAGETYPE_FOR_MAKE} ; do
		if [ -h ${KERNEL_OUTPUT_DIR}/$imageType ] ; then
			linkpath=`readlink -n ${KERNEL_OUTPUT_DIR}/$imageType`
			realpath=`readlink -fn ${KERNEL_OUTPUT_DIR}/$imageType`
			mv -f $realpath $realpath.bak
			tmp_path=$tmp_path" "$imageType"#"$linkpath"#"$realpath
		elif [ -f ${KERNEL_OUTPUT_DIR}/$imageType ]; then
			mv -f ${KERNEL_OUTPUT_DIR}/$imageType ${KERNEL_OUTPUT_DIR}/$imageType.bak
			tmp_path=$tmp_path" "$imageType"##"
		fi
	done
	use_alternate_initrd=CONFIG_INITRAMFS_SOURCE=${B}/usr/${INITRAMFS_IMAGE_NAME}.cpio.gz
	kernel_do_compile
	# Restoring kernel image
	for tp in $tmp_path ; do
		imageType=`echo $tp|cut -d "#" -f 1`
		linkpath=`echo $tp|cut -d "#" -f 2`
		realpath=`echo $tp|cut -d "#" -f 3`
		if [ -n "$realpath" ]; then
			mv -f $realpath $realpath.initramfs
			mv -f $realpath.bak $realpath
			ln -sf $linkpath.initramfs ${B}/${KERNEL_OUTPUT_DIR}/$imageType.initramfs
		else
			mv -f ${KERNEL_OUTPUT_DIR}/$imageType ${KERNEL_OUTPUT_DIR}/$imageType.initramfs
			mv -f ${KERNEL_OUTPUT_DIR}/$imageType.bak ${KERNEL_OUTPUT_DIR}/$imageType
		fi
	done
}
