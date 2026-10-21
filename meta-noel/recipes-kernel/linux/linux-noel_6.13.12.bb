SUMMARY = "Custom linux-yocto kernel for Frontgrade Gaisler NOEL-V"
LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://COPYING;md5=6bc538ed5bd9a7fc9398086aedcd7e46"

FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

inherit kernel kernel-yocto

LINUX_VERSION = "6.13.12"
PV = "${LINUX_VERSION}"
PR = "r0"

SRCREV = "9b249e60a5a83f49f2a65bfb808c0c058ff12a61"

SRC_URI = "git://git.kernel.org/pub/scm/linux/kernel/git/stable/linux.git;protocol=https;branch=linux-6.13.y \
    file://0001-serial-apbuart-Move-port-configuration-into-probe-fu.patch \
    file://0002-serial-apbuart-Remove-SPARC-dependency.patch \
    file://0003-serial-apbuart-Get-index-of-serial-line-from-DT-alia.patch \
    file://0004-serial-apbuart-Make-it-compatible-with-8250.patch \
    file://0005-phy-micrel-Add-phy_id-matching-for-KSZ9021GN.patch \
    file://0006-arch-riscv-Add-noel-defconfigs.patch \
    file://0007-watchdog-Add-GRWATCHDOG-watchdog-driver.patch \
    file://0008-watchdog-grwatchdog-Access-HW-registers-through-the-.patch \
    file://0009-watchdog-grwatchdog-Remove-dependency-on-SPARC32.patch \
    file://0010-clk-gaisler-Add-support-for-clock-gating-unit-GRCG.patch \
    file://0011-clk-grcg-Access-HW-registers-through-the-generic-reg.patch \
    file://0012-clk-grcg-Remove-dependency-on-SPARC_LEON.patch \
    file://0013-apbuart-Add-clock-gate-handling.patch \
    file://0014-can-grcan-Add-clock-gate-handling.patch \
    file://0015-i2c-ocores-Support-little-endian-register-accesses-f.patch \
    file://0016-spi-spi-fsl-spi-Support-little-endian-register-acces.patch \
    file://0017-spi-spi-fsl-spi-Read-clock-frequency-using-common-cl.patch \
    file://0018-spi-spi-fsl-spi-Add-return-code-from-fsl_spi_grlib_p.patch \
    file://0019-spi-spi-fsl-spi-Add-clock-gate-handling.patch \
    file://0020-spi-spi-fsl-spi-Verify-that-the-controller-could-be-.patch \
    file://0021-spi-spi-fsl-spi-Add-option-to-ignore-SPI_SEL-input-s.patch \
    file://0022-gpio-grgpio-Use-endianness-of-the-device-for-registe.patch \
    file://0023-gpio-grgpio-Add-compatible-string-for-matching.patch \
    file://0024-serial-apbuart-Use-endianness-of-the-device-for-regi.patch \
    file://0025-serial-apbuart-Add-earlycon-support.patch \
    file://0026-serial-apbuart-Add-support-for-two-stop-bits.patch \
    file://0027-greth-Do-not-reset-GRETH-when-EDCL-is-active.patch \
    file://0028-greth-Limit-usage-to-given-phy-address-when-fixed-ph.patch \
    file://0029-greth-Increment-correct-counters-on-FIFO-overruns-an.patch \
    file://0030-greth-Add-clock-gate-handling.patch \
    file://0031-net-greth-Return-ENODEV-if-MDIO-link-is-unavailable-.patch \
    file://0032-net-greth-return-ENODEV-on-MDIO-link-failure.patch \
    file://0033-net-greth-Use-physical-address-for-MDIO-bus-ID.patch \
    file://0034-net-greth-Avoid-busy-looping-in-wait_for_mdio.patch \
    file://0035-net-greth-Increase-MDIO-poll-timeout-from-40-ms-to-1.patch \
    file://0036-net-greth-Drop-use-of-of_io-re-un-map.patch \
    file://0037-net-greth-Switch-to-device_property_.patch \
    file://0038-net-greth-Drop-of-references-from-functions-and-vari.patch \
    file://0039-net-greth-Get-irq-on-probe-using-generic-platform-fu.patch \
    file://0040-net-greth-Add-compatible-match-string.patch \
    file://0041-net-greth-Make-driver-use-native-endianness-for-io.patch \
    file://0042-net-greth-Remove-SPARC-dependency.patch \
    file://0043-net-greth-Extract-common-phy-link-functions.patch \
    file://0044-net-greth-External-MDIO-init.patch \
    file://0045-net-greth-Cleanup-MDIO-bus-and-PHY-on-remove.patch \
    file://0046-net-greth-Fix-DMA-mapping-size-for-RX-SKBs.patch \
    file://0047-net-greth-Request-shared-interrupts.patch \
    file://0048-net-greth-Use-napi_alloc_skb-when-refilling-RX-ring.patch \
    file://0049-net-greth-Add-support-for-fixed-link-PHY.patch \
    file://0050-net-greth-Use-ioread-when-reading-hardware-registers.patch \
    file://0051-net-greth-Introduce-greth_main.patch \
    file://0052-net-greth-Move-regs-to-hardware-interface.patch \
    file://0053-net-greth-Move-detection-of-capabilities-to-hwif.patch \
    file://0054-net-greth-Make-descriptor-table-size-configurable-th.patch \
    file://0055-net-greth-Set-descriptor-table-address-through-hwif.patch \
    file://0056-net-greth-Make-tx-rx-_bd_base-pointers-generic.patch \
    file://0057-net-greth-Add-get_status-descriptor-operation-to-hwi.patch \
    file://0058-net-greth-Add-set_addr-descriptor-operation-to-hwif.patch \
    file://0059-net-greth-Add-get_addr-descriptor-operation-to-hwif.patch \
    file://0060-net-greth-Add-is_completed-descriptor-operation-to-h.patch \
    file://0061-net-greth-Add-clear-descriptor-operation-to-hwif.patch \
    file://0062-net-greth-Add-get_pkt_len-descriptor-operation-to-hw.patch \
    file://0063-net-greth-Add-is_hw_checksummed-descriptor-operation.patch \
    file://0064-net-greth-Properly-check-for-set-flags-in-is_hw_chec.patch \
    file://0065-net-greth-Add-set_en_bit-descriptor-operation-to-hwi.patch \
    file://0066-net-greth-Add-get_errors-descriptor-operation-for-TX.patch \
    file://0067-net-greth-Add-get_errors-descriptor-operation-for-RX.patch \
    file://0068-net-greth-Add-enable-descriptor-operation-for-TX.patch \
    file://0069-net-greth-Add-enable-descriptor-operation-for-RX.patch \
    file://0070-net-greth-Make-descriptor-lookup-generic.patch \
    file://0071-net-greth-Use-dma_addr_t-instead-of-u32-for-dma-addr.patch \
    file://0072-net-greth-Use-dma-pool-for-descriptor-table-allocati.patch \
    file://0073-net-greth-Make-flags-to-DMA-pool-configurable-throug.patch \
    file://0074-net-greth-Make-descriptor-table-alignment-configurab.patch \
    file://0075-net-greth-Align-address-of-tx-rx-descriptor-tables-t.patch \
    file://0076-net-greth-Move-set_hash_filter-handling-to-hwif.patch \
    file://0077-net-greth-Move-GRETH-GRETH_GBIT-specific-registers-t.patch \
    file://0078-net-greth-Make-max-frame-size-configurable.patch \
    file://0079-net-greth-Add-GRETH2-support.patch \
    file://0080-net-greth-Add-support-for-changing-MTU-size.patch \
    file://0081-net-greth-Fail-probe-on-MDIO-configuration-mismatch.patch \
    file://0082-net-greth-Add-64-bit-DMA-addressing-support.patch \
    file://0083-net-greth-Document-the-greth-hwif.patch \
    file://0084-dt-bindings-net-Add-Frontgrade-Gaisler-GRETH.patch \
    file://0085-sparc-Use-generic-implementations-for-of_-compat-pro.patch \
    file://0086-of-Drop-possibility-to-override-of_-compat-prop-node.patch \
    file://0087-regmap-Move-selecting-for-REGMAP_MDIO-and-REGMAP_IRQ.patch \
    file://0088-mdio-Add-Frontgrade-Gaisler-MDIO-bus-controller.patch \
    file://0089-net-mdio-Allow-registering-PHYs-from-software-nodes.patch \
    file://0090-net-mdio-Introduce-fwnode_register_mdiobus.patch \
    file://0091-net-mdio-Introduce-devm_fwnode_mdiobus_register.patch \
    file://0092-net-mdio-Introduce-fwnode_phy_connect.patch \
    file://0093-net-greth-Use-fwnode-for-external-phy-handling.patch \
    file://0094-net-grmdio-Switch-to-fwnode_mdiobus_register.patch \
    file://0095-can-grcan-Add-clock-handling.patch \
    file://0096-can-grcan-add-FD-capability-detection-and-nominal-bi.patch \
    file://0097-can-grcan-optimize-DMA-by-32-bit-accesses.patch \
    file://0098-can-grcan-set-DMA-mask-for-GRCAN-and-GRCANFD-to-32-b.patch \
    file://0099-can-grcan-Add-saving-and-restoring-of-CAN-FD-baud-ra.patch \
    file://0100-can-grcan-Reserve-space-between-cap-and-next-registe.patch \
    file://0101-can-grcan-Add-CANFD-support-alongside-legacy-CAN.patch \
    file://0102-riscv-defconfig-Enable-8250-serial-in-NOEL-defconfig.patch \
    file://0103-net-greth-Fix-cleanup-of-PHY-and-mdio-bus-on-probe.patch \
    file://0104-riscv-defconfig-Increase-max-number-of-8250-UARTs.patch \
    file://0105-can-grcan-Disable-CanOPEN-in-GRCANFD-when-present.patch \
    file://0106-can-grcan-Request-interrupt-as-level-interrupt.patch \
    file://0107-dt-bindings-mtd-Add-documentation-for-Frontgrade-Gai.patch \
    file://0108-mtd-rawnand-Add-tCS3_min-and-tVDLY-to-SDR-timings.patch \
    file://0109-mtd-rawnand-Add-driver-Frontgrade-Gaisler-NANDFCTRL2.patch \
    file://0110-Set-version-suffix-for-NOEL-Linux-6.13-1.2-release.patch \
    file://defconfig \
"


# wrynose promotes patch-status from WARN_QA to ERROR_QA, suppress it
ERROR_QA:remove = "patch-status"
WARN_QA:remove = "patch-status"

ARCH               = "riscv"
COMPATIBLE_MACHINE = "noel64|noel32"

KBUILD_DEFCONFIG:noel64 ?= ""
KCONFIG_MODE = "--alldefconfig"
