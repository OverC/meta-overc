SUMMARY = "Essential / minimal initialization service"
DESCRIPTION = "A tool for the initial essential setup"

LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/GPL-2.0-only;md5=801f80980d171dd6425610833a22dbe6"

RDEPENDS:${PN} = "util-linux bash pflask"

SRC_URI = "file://essential-autostart \
           file://essential-autostart.service \
           file://reload-dom0-snapshot \
           file://reload-dom0-snapshot.service \
           file://daemonize-sigusr1-wait.c \
	   file://essential-opt-mount.service \
	   file://essential-opt-mount \
"

SRC_FILES_LIST = "essential-autostart \
                  reload-dom0-snapshot \
                  essential-opt-mount \
"

inherit systemd
SYSTEMD_PACKAGES = "${PN}"
SYSTEMD_SERVICE:${PN} = "essential-autostart.service reload-dom0-snapshot.service essential-opt-mount.service"

do_compile() {
	${CC} ${CFLAGS} ${LDFLAGS} -Wall ${UNPACKDIR}/daemonize-sigusr1-wait.c -o ${B}/daemonize-sigusr1-wait
}

do_install() {
    install -d ${D}/${sbindir}
    install -m 0755 ${B}/daemonize-sigusr1-wait ${D}/${sbindir}
    for i in ${SRC_FILES_LIST}; do
        install -m 0755 ${UNPACKDIR}/${i} ${D}/${sbindir}
    done

    install -d ${D}${systemd_unitdir}/system/
    install -m 0644 ${UNPACKDIR}/essential-autostart.service ${D}${systemd_unitdir}/system/
    install -m 0644 ${UNPACKDIR}/reload-dom0-snapshot.service ${D}${systemd_unitdir}/system/
    install -m 0644 ${UNPACKDIR}/essential-opt-mount.service ${D}${systemd_unitdir}/system/
}

FILES:${PN} += "${sbin} \
                ${systemd_unitdir}/system \
                ${sysconfdir} \
"

# Legacy C code: GCC 15 (gnu23 default) turns K&R-era declarations and
# pointer mismatches into hard errors. Keep these building.
CFLAGS += "-std=gnu11 -Wno-error=implicit-function-declaration -Wno-error=int-conversion -Wno-error=implicit-int -Wno-error=incompatible-pointer-types -Wno-error=return-mismatch"
