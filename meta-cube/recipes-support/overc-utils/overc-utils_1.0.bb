SUMMARY = "OverC support utilities"
LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://source/COPYING;md5=751419260aa954499f7abaabaa882bbe"

FILESEXTRAPATHS:prepend := "${THISDIR}:"

SRC_URI = " \
    file://source/cube-cmd \
    file://source/c3-cap \
    file://source/cube-ctl \
    file://source/cube-cfg \
    file://source/nctl \
    file://source/cube \
    file://source/cube-console \
    file://source/COPYING \
    file://source/cube-device \
    file://source/13-cube-device.rules \
    file://source/cube-device.sh \
    file://source/cube-device-functions \
    file://source/c3-completions \
    file://source/c3-construct \
    file://source/c3-cmds/ \
"

do_install() {
    install -d ${D}${bindir}
    install -d ${D}${sbindir}

    # The rest are local utilities
    install -m755 ${UNPACKDIR}/source/cube-console ${D}${sbindir}
    install -m755 ${UNPACKDIR}/source/cube-ctl ${D}${sbindir}
    install -m755 ${UNPACKDIR}/source/cube-cmd ${D}${sbindir}
    install -m755 ${UNPACKDIR}/source/c3-cap ${D}${sbindir}
    install -m755 ${UNPACKDIR}/source/cube-cfg ${D}${sbindir}
    install -m755 ${UNPACKDIR}/source/cube ${D}${sbindir}
    install -m755 ${UNPACKDIR}/source/nctl ${D}${sbindir}

    install -d ${D}${sbindir}/c3-cmds
    install -m755 ${UNPACKDIR}/source/c3-cmds/* ${D}${sbindir}/c3-cmds
    install -m755 ${UNPACKDIR}/source/c3-construct ${D}${sbindir}

    # alias "cube" as "c3"
    (
	cd ${D}${sbindir}/
	ln -sf cube c3
	ln -sf cube-cfg c3-cfg
	ln -sf cube-cmd c3-cmd
	ln -sf cube-ctl c3-ctl
	ln -sf cube-console c3-console
    )

    # device manamage support
    install -m755 ${UNPACKDIR}/source/cube-device ${D}${sbindir}
    install -d ${D}${sysconfdir}/udev/scripts
    install -d ${D}${sysconfdir}/udev/rules.d
    install -d ${D}${sysconfdir}/cube-device
    install -m755 ${UNPACKDIR}/source/cube-device.sh ${D}${sysconfdir}/udev/scripts
    install -m644 ${UNPACKDIR}/source/13-cube-device.rules ${D}${sysconfdir}/udev/rules.d
    install -m644 ${UNPACKDIR}/source/cube-device-functions ${D}${sysconfdir}/cube-device

    install -d ${D}${datadir}/bash-completion
    install -d ${D}${datadir}/bash-completion/completions
    install -m644 ${UNPACKDIR}/source/c3-completions ${D}${datadir}/bash-completion/completions/c3
}

PACKAGES =+ "overc-device-utils"

FILES:${PN} += "/opt/${BPN} ${datadir}/bash-completion \
               ${bindir} ${sbindir} ${localstatedir}/lib/cube-cmd-server/"

FILES:overc-device-utils += "${sbindir}/cube-device ${sysconfdir}/udev ${sysconfdir}/cube-device"

RDEPENDS:${PN} += "bash dtach nanomsg udev systemd-extra-utils jq overc-installer udocker \
                   sed which grep util-linux-nsenter util-linux-column util-linux-setsid \
                   util-linux-script \
"
