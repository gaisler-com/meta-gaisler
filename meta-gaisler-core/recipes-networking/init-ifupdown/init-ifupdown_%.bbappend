FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

ETH_MODE    ?= "dhcp"

SRC_URI += " \
    file://interfaces \
    file://interfaces.dhcp   \
    file://interfaces.static \
"

do_install:append() {
    if ${@bb.utils.contains('DISTRO_FEATURES', 'network-config', 'true', 'false', d)}; then
        install -d ${D}${sysconfdir}/network
        install -m 0644 ${UNPACKDIR}/interfaces \
            ${D}${sysconfdir}/network/interfaces

        if [ "${ETH_MODE}" = "static" ]; then
            cat ${UNPACKDIR}/interfaces.static \
                >> ${D}${sysconfdir}/network/interfaces
            sed -i -e "s,@ETH_IP@,${ETH_IP},g" \
                ${D}${sysconfdir}/network/interfaces
            sed -i -e "s,@ETH_NETMASK@,${ETH_NETMASK},g" \
                ${D}${sysconfdir}/network/interfaces
            # A target on a network without a router has no gateway.
            if [ -n "${ETH_GATEWAY}" ]; then
                sed -i -e "s,@ETH_GATEWAY@,${ETH_GATEWAY},g" \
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
