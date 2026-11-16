FILESEXTRAPATHS:prepend:gaisler := "${THISDIR}/files:"

GAISLER_ETH_MODE ?= "dhcp"

SRC_URI:append:gaisler = " \
    file://interfaces \
    file://interfaces.dhcp   \
    file://interfaces.static \
"

do_install:append:gaisler() {
    if ${@bb.utils.contains('DISTRO_FEATURES', 'network-config', 'true', 'false', d)}; then
        install -d ${D}${sysconfdir}/network
        install -m 0644 ${UNPACKDIR}/interfaces \
            ${D}${sysconfdir}/network/interfaces

        if [ "${GAISLER_ETH_MODE}" = "static" ]; then
            cat ${UNPACKDIR}/interfaces.static \
                >> ${D}${sysconfdir}/network/interfaces
            sed -i -e "s,@ETH_IP@,${GAISLER_ETH_IP},g" \
                ${D}${sysconfdir}/network/interfaces
            sed -i -e "s,@ETH_NETMASK@,${GAISLER_ETH_NETMASK},g" \
                ${D}${sysconfdir}/network/interfaces
            # A target on a network without a router has no gateway.
            if [ -n "${GAISLER_ETH_GATEWAY}" ]; then
                sed -i -e "s,@ETH_GATEWAY@,${GAISLER_ETH_GATEWAY},g" \
                    ${D}${sysconfdir}/network/interfaces
            else
                sed -i -e "/@ETH_GATEWAY@/d" \
                    ${D}${sysconfdir}/network/interfaces
            fi
        else
            cat ${UNPACKDIR}/interfaces.dhcp \
                >> ${D}${sysconfdir}/network/interfaces
        fi

    fi
}
