SUMMARY = "Custom linux-yocto kernel for Frontgrade Gaisler LEON"
LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://COPYING;md5=6bc538ed5bd9a7fc9398086aedcd7e46"

FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

inherit kernel kernel-yocto

require ${THISDIR}/leon-bundle-initramfs.inc

LINUX_VERSION = "6.13.12"
PV = "${LINUX_VERSION}"
PR = "r0"

# v6.13.12, the same base linux-noel builds on.
SRCREV = "9b249e60a5a83f49f2a65bfb808c0c058ff12a61"

SRC_URI = "git://git.kernel.org/pub/scm/linux/kernel/git/stable/linux.git;protocol=https;branch=linux-6.13.y \
    file://0001-sparc32-leon-Build-with-mcpu-leon3-for-SPARC_LEON.patch \
    file://0002-sparc32-leon-Add-support-for-atomic-operations-with-.patch \
    file://0003-sparc32-leon-Require-CAS-for-SMP.patch \
    file://0004-sparc-optimize-MMU-fault-trap-entry.patch \
    file://0005-sparc-leon-workaround-for-MMU-errata.patch \
    file://0006-sparc-leon-Distinguish-between-IRQMP-and-IRQAMP-inte.patch \
    file://0007-sparc32-leon-Flush-TLBs-of-other-CPUs-using-crosscal.patch \
    file://0008-sparc32-Synchronize-user-stack-on-fork-and-clone.patch \
    file://0009-sparc32-leon-Handle-self-clearing-FSR.ftt-when-savin.patch \
    file://0010-sparc32-leon-Fix-description-of-SPARC_LEON-config-op.patch \
    file://0011-sparc32-leon-Add-cpuinfo-for-LEON5-and-add-fpuinfo-f.patch \
    file://0012-greth-Do-not-reset-GRETH-when-EDCL-is-active.patch \
    file://0013-sparc32-leon-prevent-long-uart-fifo-discovery-loop.patch \
    file://0014-sparc-Make-PAGE_NONE-a-valid-PTE.patch \
    file://0015-spi-Add-support-for-Frontgrade-Gaisler-SPIMCTRL.patch \
    file://0016-tty-serial-apbuart-Clear-error-and-break-bits-at-pro.patch \
    file://0017-sparc32-leon-Align-flush-instructions-for-N2X.patch \
    file://0018-sparc32-leon-Add-configuration-option-for-enabling-m.patch \
    file://0019-sparc32-leon-Support-futex-atomic-operations-on-SMP-.patch \
    file://0020-phy-micrel-Add-phy_id-matching-for-KSZ9021GN.patch \
    file://0021-sparc32-leon-Add-leon_defconfig.patch \
    file://0022-sparc32-leon-Make-what-mcpu-to-be-used-configurable-.patch \
    file://0023-drivers-perf-Add-driver-for-L4STAT-in-GR740-configur.patch \
    file://0024-sparc32-leon-Call-install_leon_pmc-early-to-enable-p.patch \
    file://0025-sparc32-leon-Use-banner-name-property-when-available.patch \
    file://0026-tty-serial-apbuart-Fix-buffer-overrun-when-exceeding.patch \
    file://0027-tty-serial-apbuart-Make-maximum-number-of-uarts-conf.patch \
    file://0028-greth-Limit-usage-to-given-phy-address-when-fixed-ph.patch \
    file://0029-greth-Increment-correct-counters-on-FIFO-overruns-an.patch \
    file://0030-sparc32-leon-Extend-leon-idle-fixup-with-additional-.patch \
    file://0031-drivers-perf-l4stat-Fix-a-few-build-warnings-with-W-.patch \
    file://0032-sparc32-leon-Make-wait-time-when-starting-a-CPU-conf.patch \
    file://0033-sparc32-leon-Implement-support-for-stopping-CPUs-in-.patch \
    file://0034-mm-page_alloc-Add-scheduling-point-to-free_reserved_.patch \
    file://0035-sparc32-Initialize-max_mapnr-earlier-on-init.patch \
    file://0036-sparc32-leon-Use-pfn_valid-in-paging_setup-and-drop-.patch \
    file://0037-sparc32-Add-sparsemem-support.patch \
    file://0038-mm-Introduce-ARCH_SUPPORTS_DEFERRED_STRUCT_PAGE_INIT.patch \
    file://0039-sparc32-Support-deferred-struct-page-init.patch \
    file://0040-sparc32-leon-Add-early-GPTIMER-watchdog-support.patch \
    file://0041-watchdog-Add-GPTIMER-watchdog-driver.patch \
    file://0042-dt-bindings-watchdog-Document-GPTIMER-watchdog-bindi.patch \
    file://0043-sparc32-Call-of_clk_init-from-time_init.patch \
    file://0044-dt-bindings-clock-gaisler-Add-clock-bindings-for-clo.patch \
    file://0045-clk-gaisler-Add-support-for-clock-gating-unit-GRCG.patch \
    file://0046-drivers-perf-l4stat-Add-clock-gate-handling.patch \
    file://0047-can-grcan-Add-clock-gate-handling.patch \
    file://0048-sparc32-leon-grpci2-Add-clock-gate-handling.patch \
    file://0049-spi-spi-fsl-spi-Add-return-code-from-fsl_spi_grlib_p.patch \
    file://0050-spi-spi-fsl-spi-Add-clock-gate-handling.patch \
    file://0051-tty-serial-apbuart_console-Add-clock-gate-handling.patch \
    file://0052-tty-serial-apbuart-Add-clock-gate-handling.patch \
    file://0053-greth-Add-clock-gate-handling.patch \
    file://0054-dt-bindings-watchdog-Document-GRWATCHDOG-watchdog-bi.patch \
    file://0055-watchdog-Add-GRWATCHDOG-watchdog-driver.patch \
    file://0056-sparc-Add-36-bit-wide-addressing-support.patch \
    file://0057-serial-apbuart-Clear-UART_CTRL_FL-in-set_termios.patch \
    file://0058-sparc32-leon-Properly-handle-reference-counting-in-l.patch \
    file://0059-of-pdt-Restore-unique_id-after-property-reuse.patch \
    file://0060-net-greth-Return-ENODEV-if-MDIO-link-is-unavailable-.patch \
    file://0061-net-greth-return-ENODEV-on-MDIO-link-failure.patch \
    file://0062-net-greth-Use-physical-address-for-MDIO-bus-ID.patch \
    file://0063-sparc32-Respect-force-flag-when-setting-irq-affinity.patch \
    file://0064-sparc32-Skip-creating-already-created-platform-devic.patch \
    file://0065-sparc32-Add-possibility-to-skip-internal-timer-frame.patch \
    file://0066-sparc32-Add-call-to-timer_probe-in-time_init.patch \
    file://0067-sparc32-leon-Skip-timer-handling-if-external-timer-d.patch \
    file://0068-clocksource-Add-GPTIMER-timer-driver.patch \
    file://0069-dt-bindings-timer-Add-Frontgrade-Gaisler-GPTIMER-tim.patch \
    file://0070-clocksource-Add-LEON-up-counter-based-clocksource-dr.patch \
    file://0071-dt-bindings-timer-Add-LEON-up-counter-clocksource-bi.patch \
    file://0072-tracing-Introduce-ARCH_FTRACE_RET_ADDR_STACK_TRACER.patch \
    file://0073-sparc-Split-ptrace-header-into-one-64-and-32-variant.patch \
    file://0074-sparc64-Move-stacktrace-to-stacktrace_64.patch \
    file://0075-sparc32-Add-basic-stacktrace-support.patch \
    file://0076-sparc32-leon-Fast-forward-return-PC-if-CPU-idle-gets.patch \
    file://0077-sparc64-Rename-mount.S-to-mount_64.S.patch \
    file://0078-sparc32-Introduce-CAS-based-cmpxchg_u8.patch \
    file://0079-sparc32-leon-Disable-trace-on-nmi-function.patch \
    file://0080-sparc32-leon-Disable-ftrace-in-leon_mm.patch \
    file://0081-sparc32-Add-basic-function-tracer-support.patch \
    file://0082-sparc64-Move-ftrace-into-sparc64-variant.patch \
    file://0083-sparc32-Inline-arch_irq-functions.patch \
    file://0084-sparc32-ftrace-Add-RECORD_MCOUNT-support.patch \
    file://0085-sparc32-Add-dynamic-ftrace-support.patch \
    file://0086-sparc32-leon-Add-support-for-IPI-tracing.patch \
    file://0087-sparc32-cacheflush-Disable-preemption-in-copy_to_use.patch \
    file://0088-sparc32-Disable-preemption-when-doing-atomic-actions.patch \
    file://0089-sparc32-Avoid-calling-resched-after-nmi.patch \
    file://0090-sparc32-rtrap-Call-preempt_schedule_irq-when-preempt.patch \
    file://0091-sparc32-srmmu-Convert-spinlock-to-raw-spinlock.patch \
    file://0092-sparc32-srmmu-Avoid-using-smp_processor_id.patch \
    file://0093-sparc32-Use-seqcount_t-instead-of-seqlock-for-timer_.patch \
    file://0094-sparc32-Use-raw-spinlock-for-cross-calls.patch \
    file://0095-sparc32-Select-ARCH_SUPPORTS_RT.patch \
    file://0096-sparc32-Add-support-for-preempt-lazy.patch \
    file://0097-sparc32-Enable-lockdep-support.patch \
    file://0098-sparc32-leon-Fix-leonsmp_ipi_interrupt-to-handle-pt_.patch \
    file://0099-sparc32-irq-Convert-spi_-lock-unlock-to-raw_spin_-lo.patch \
    file://0100-sparc32-leon-irq-Convert-spin_-lock-unlock-to-raw_sp.patch \
    file://0101-sparc32-prom-Convert-prom_lock-to-raw_spin_lock.patch \
    file://0102-sparc32-leon-grpci2-Convert-spin_lock-to-raw_spin_lo.patch \
    file://0103-sparc32-fault-Check-faulthandler_disabled-on-page-fa.patch \
    file://0104-sparc32-fault-Avoid-NULL-pointer-dereference-in-faul.patch \
    file://0105-sparc32-Add-TRACE_IRQ_FLAGS-support.patch \
    file://0106-sparc32-Re-check-TIF_NEED_RESCHED-on-exit-to-user.patch \
    file://0107-sparc32-rtrap-Restore-psr-on-exit-to-user.patch \
    file://0108-sparc32-Make-restore_current-atomic.patch \
    file://0109-sparc32-leon-Keep-irqs-disabled-after-ipi-until-rtra.patch \
    file://0110-sched-dlserver-Increase-period-to-4-seconds-of-the-d.patch \
    file://0111-serial-apbuart-Use-uart_prepare_sysrq_char-to-handle.patch \
    file://0112-serial-apbuart-Link-console-to-port.patch \
    file://0113-serial-apbuart-Remove-spin_lock_init-on-uart_port-s-.patch \
    file://0114-serial-apbuart-Switch-to-nbcon-console.patch \
    file://0115-serial-apbuart-Use-locks-when-accessing-ctrl-registe.patch \
    file://0116-serial-apbuart-Reserve-resource-before-mapping-devic.patch \
    file://0117-serial-apbuart-Unmap-device-memory-when-releasing-po.patch \
    file://0118-serial-apbuart-Ensure-to-pre-configure-ports-once.patch \
    file://0119-serial-apbuart-Factor-out-the-port-configuration-fun.patch \
    file://0120-serial-apbuart-Allow-non-OF-devices-to-be-registered.patch \
    file://0121-serial-apbuart-Assign-port-to-non-OF-device-on-probe.patch \
    file://0122-serial-apbuart-Add-support-for-removing-one-port.patch \
    file://0123-serial-apbuart-Use-resource-information-when-assigni.patch \
    file://0124-gpio-grgpio-Fix-possible-circular-locking-dependency.patch \
    file://0125-gpio-grgpio-Make-driver-OF-independent.patch \
    file://0126-net-greth-Avoid-busy-looping-in-wait_for_mdio.patch \
    file://0127-net-greth-Increase-MDIO-poll-timeout-from-40-ms-to-1.patch \
    file://0128-net-greth-Drop-use-of-of_io-re-un-map.patch \
    file://0129-net-greth-Switch-to-device_property_.patch \
    file://0130-net-greth-Drop-of-references-from-functions-and-vari.patch \
    file://0131-net-greth-Get-irq-on-probe-using-generic-platform-fu.patch \
    file://0132-net-greth-Add-compatible-match-string.patch \
    file://0133-net-greth-Make-driver-use-native-endianness-for-io.patch \
    file://0134-net-greth-Remove-SPARC-dependency.patch \
    file://0135-net-greth-Extract-common-phy-link-functions.patch \
    file://0136-net-greth-External-MDIO-init.patch \
    file://0137-net-greth-Cleanup-MDIO-bus-and-PHY-on-remove.patch \
    file://0138-net-greth-Fix-DMA-mapping-size-for-RX-SKBs.patch \
    file://0139-net-greth-Request-shared-interrupts.patch \
    file://0140-net-greth-Use-napi_alloc_skb-when-refilling-RX-ring.patch \
    file://0141-net-greth-Add-support-for-fixed-link-PHY.patch \
    file://0142-net-greth-Use-ioread-when-reading-hardware-registers.patch \
    file://0143-net-greth-Introduce-greth_main.patch \
    file://0144-net-greth-Move-regs-to-hardware-interface.patch \
    file://0145-net-greth-Move-detection-of-capabilities-to-hwif.patch \
    file://0146-net-greth-Make-descriptor-table-size-configurable-th.patch \
    file://0147-net-greth-Set-descriptor-table-address-through-hwif.patch \
    file://0148-net-greth-Make-tx-rx-_bd_base-pointers-generic.patch \
    file://0149-net-greth-Add-get_status-descriptor-operation-to-hwi.patch \
    file://0150-net-greth-Add-set_addr-descriptor-operation-to-hwif.patch \
    file://0151-net-greth-Add-get_addr-descriptor-operation-to-hwif.patch \
    file://0152-net-greth-Add-is_completed-descriptor-operation-to-h.patch \
    file://0153-net-greth-Add-clear-descriptor-operation-to-hwif.patch \
    file://0154-net-greth-Add-get_pkt_len-descriptor-operation-to-hw.patch \
    file://0155-net-greth-Add-is_hw_checksummed-descriptor-operation.patch \
    file://0156-net-greth-Properly-check-for-set-flags-in-is_hw_chec.patch \
    file://0157-net-greth-Add-set_en_bit-descriptor-operation-to-hwi.patch \
    file://0158-net-greth-Add-get_errors-descriptor-operation-for-TX.patch \
    file://0159-net-greth-Add-get_errors-descriptor-operation-for-RX.patch \
    file://0160-net-greth-Add-enable-descriptor-operation-for-TX.patch \
    file://0161-net-greth-Add-enable-descriptor-operation-for-RX.patch \
    file://0162-net-greth-Make-descriptor-lookup-generic.patch \
    file://0163-net-greth-Use-dma_addr_t-instead-of-u32-for-dma-addr.patch \
    file://0164-net-greth-Use-dma-pool-for-descriptor-table-allocati.patch \
    file://0165-net-greth-Make-flags-to-DMA-pool-configurable-throug.patch \
    file://0166-net-greth-Make-descriptor-table-alignment-configurab.patch \
    file://0167-net-greth-Align-address-of-tx-rx-descriptor-tables-t.patch \
    file://0168-net-greth-Move-set_hash_filter-handling-to-hwif.patch \
    file://0169-net-greth-Move-GRETH-GRETH_GBIT-specific-registers-t.patch \
    file://0170-net-greth-Make-max-frame-size-configurable.patch \
    file://0171-net-greth-Add-GRETH2-support.patch \
    file://0172-net-greth-Add-support-for-changing-MTU-size.patch \
    file://0173-net-greth-Fail-probe-on-MDIO-configuration-mismatch.patch \
    file://0174-net-greth-Add-64-bit-DMA-addressing-support.patch \
    file://0175-net-greth-Document-the-greth-hwif.patch \
    file://0176-dt-bindings-net-Add-Frontgrade-Gaisler-GRETH.patch \
    file://0177-sparc-Use-generic-implementations-for-of_-compat-pro.patch \
    file://0178-of-Drop-possibility-to-override-of_-compat-prop-node.patch \
    file://0179-regmap-Move-selecting-for-REGMAP_MDIO-and-REGMAP_IRQ.patch \
    file://0180-mdio-Add-Frontgrade-Gaisler-MDIO-bus-controller.patch \
    file://0181-net-mdio-Allow-registering-PHYs-from-software-nodes.patch \
    file://0182-net-mdio-Introduce-fwnode_register_mdiobus.patch \
    file://0183-net-mdio-Introduce-devm_fwnode_mdiobus_register.patch \
    file://0184-net-mdio-Introduce-fwnode_phy_connect.patch \
    file://0185-net-greth-Use-fwnode-for-external-phy-handling.patch \
    file://0186-net-grmdio-Switch-to-fwnode_mdiobus_register.patch \
    file://0187-can-grcan-Add-clock-handling.patch \
    file://0188-can-grcan-add-FD-capability-detection-and-nominal-bi.patch \
    file://0189-can-grcan-optimize-DMA-by-32-bit-accesses.patch \
    file://0190-can-grcan-set-DMA-mask-for-GRCAN-and-GRCANFD-to-32-b.patch \
    file://0191-can-grcan-Add-saving-and-restoring-of-CAN-FD-baud-ra.patch \
    file://0192-can-grcan-Reserve-space-between-cap-and-next-registe.patch \
    file://0193-can-grcan-Add-CANFD-support-alongside-legacy-CAN.patch \
    file://0194-sparc32-leon-Replace-CONFIG_EMBEDDED-with-CONFIG_EXP.patch \
    file://0195-sparc32-Allow-forced-irq-threading.patch \
    file://0196-sparc32-Fix-pgd-lookup-in-vmalloc-fault-handling.patch \
    file://0197-net-greth-Fix-cleanup-of-PHY-and-mdio-bus-on-probe.patch \
    file://0198-can-grcan-Disable-CanOPEN-in-GRCANFD-when-present.patch \
    file://0199-can-grcan-Request-interrupt-as-level-interrupt.patch \
    file://0200-dt-bindings-mtd-Add-documentation-for-Frontgrade-Gai.patch \
    file://0201-mtd-rawnand-Add-tCS3_min-and-tVDLY-to-SDR-timings.patch \
    file://0202-mtd-rawnand-Add-driver-Frontgrade-Gaisler-NANDFCTRL2.patch \
    file://0203-Set-version-suffix-for-LEON-Linux-6.13-beta-3-releas.patch \
    file://0204-sparc32-Fix-64-bit-get_user-inline-asm-constraint.patch \
    file://0205-sparc32-leon-Add-erratafix-for-TN-0010.patch \
    file://0206-sparc32-leon-Add-errata-fix-for-the-TN-0018-errata.patch \
    file://0207-Implemented-SafeSU-GR765-support.patch \
    file://leon.cfg \
    file://leon-pts.cfg \
    file://defconfig \
"

# leon3/leon5 are tunes rather than overrides, so select on TUNE_FEATURES:
# this stays correct for the SoC machines (leon-gr740, leon-gr765) too.
SRC_URI += "${@bb.utils.contains('TUNE_FEATURES', 'leon5', \
    'file://leon5.cfg file://leon5-perf.cfg', 'file://leon3.cfg', d)}"
SRC_URI += " file://leon-ftrace.cfg"

# wrynose promotes patch-status from WARN_QA to ERROR_QA, suppress it
ERROR_QA:remove = "patch-status"
WARN_QA:remove = "patch-status"

ARCH               = "sparc"
COMPATIBLE_MACHINE = "leon"

# No KBUILD_DEFCONFIG: do_kernel_metadata runs before do_patch, so the in-tree
# arch/sparc/configs/leon_defconfig added by 0021-sparc32-leon-Add-leon_defconfig
# does not exist yet when it is looked up. files/defconfig is a copy of it taken
# at SRCREV; re-extract it when the patch series is regenerated.
KCONFIG_MODE = "--alldefconfig"
