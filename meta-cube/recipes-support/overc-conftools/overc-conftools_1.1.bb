#
# Core OverC configurations should be included in this package.
# Alternatively packages can RDEPEND on this package and make
# use of the included services to ensure their configurations
# are applied at the appropriate time.
#
SUMMARY = "OverC configuration tools"
DESCRIPTION = "Set of configuration files and systemd services \
  that images can include to allow for customization of images \
  through a set of supported tools. Including this package in an \
  image does not necessarily result in the configurations being \
  applied."
LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/GPL-2.0-only;md5=801f80980d171dd6425610833a22dbe6"

inherit systemd

FILESEXTRAPATHS:prepend := "${THISDIR}:"

SRC_URI = " \
    file://source/COPYING \
    file://source/overc-conftools.service \
    file://source/overc-conf.sh \
    file://source/overc-conf.d/systemid-set.sh \
    file://source/cube-admin \
    file://source/cube-network \
    file://source/cube-netconfig \
    file://source/c3-ipcfg \
    file://source/oci-device \
    file://source/dhclient-script.container \
"

S = "${UNPACKDIR}"

do_install() {
    install -d ${D}/${sysconfdir}/overc-conf
    install -m 755 ${UNPACKDIR}/source/overc-conf.sh ${D}/${sysconfdir}/overc-conf/
    install -d ${D}/${sysconfdir}/overc-conf/overc-conf.d
    install -m 755 ${UNPACKDIR}/source/overc-conf.d/systemid-set.sh ${D}/${sysconfdir}/overc-conf/overc-conf.d/

    #to create an empty system-id file to tell overc-installer
    #to bind mount it to dom0/cube-desktop to share one system
    #id between them.
    touch ${D}/${sysconfdir}/system-id

    # systemd services
    install -d ${D}${systemd_unitdir}/system
    install -m 0644 ${UNPACKDIR}/source/overc-conftools.service ${D}${systemd_unitdir}/system/

    install -d ${D}/${libexecdir}/oci/hooks.d/
    install -d ${D}/${libexecdir}/cube/hooks.d/
    install -m 755 ${UNPACKDIR}/source/cube-admin ${D}/${libexecdir}/cube/hooks.d/
    install -m 755 ${UNPACKDIR}/source/cube-network ${D}/${libexecdir}/cube/hooks.d/
    install -m 755 ${UNPACKDIR}/source/cube-netconfig ${D}/${libexecdir}/cube/hooks.d/
    install -m 755 ${UNPACKDIR}/source/oci-device ${D}/${libexecdir}/oci/hooks.d/

    install -d ${D}${sbindir}
    install -m755 ${UNPACKDIR}/source/dhclient-script.container ${D}${sbindir}
    install -m755 ${UNPACKDIR}/source/c3-ipcfg ${D}${sbindir}
}

RDEPENDS:${PN} += " \
    bash \
    "

PACKAGES =+ "${PN}-systemd"
RDEPENDS:${PN}-systemd += "${PN}"

SYSTEMD_PACKAGES = "${PN}"
SYSTEMD_SERVICE:${PN} = "overc-conftools.service"

FILES:${PN} +=  " \
    ${base_libdir}/systemd \
    ${sbindir} \
"
FILES:${PN} += "${libexecdir}/oci/hooks.d/"
FILES:${PN} += "${libexecdir}/cube/hooks.d/"
