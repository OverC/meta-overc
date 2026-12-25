# wrynose: man-db must be built with col support. Without it PROG_COL=""
# and mandb fatals ("badly formed configuration directive: ''") on every
# preformatted cat page shipped by -doc packages (e.g. openssh-doc), which
# kills do_rootfs through the update_mandb postinst intercept.
PACKAGECONFIG:append = " col"
RDEPENDS:${PN}:append = " util-linux-col"