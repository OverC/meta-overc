# wrynose: consul's 2019 GOPATH-era recipe cannot build with the Go 1.26
# toolchain (upstream went module-era years ago). Modernize to v1.21.5 here
# so cube-dom0/cube-server build against stock meta-cloud-services.
SRCREV = "3261d11abc0ae8fa92ac15acff71192ee026abf4"
PV = "1.21.5+git"
GO_INSTALL = "src/${GO_IMPORT}/"
SRC_URI = "git://${GO_IMPORT}.git;tag=v1.21.5;nobranch=1;protocol=https;destsuffix=${GO_SRCURI_DESTSUFFIX} \
           file://consul.service \
          "
LIC_FILES_CHKSUM = "file://${GO_INSTALL}/LICENSE;md5=ae715d918e7e66fd3aaecde1191d00ca"

export GO111MODULE = "on"

# go.bbclass clears ${B}/pkg before do_compile, but with GOPATH=${B} that is
# the root of the (read-only) Go module cache, and rm -rf chokes on it when
# do_compile re-runs. Clear ${B}/bin only; the module cache may persist.
do_compile[cleandirs] = "${B}/bin"

# Go needs network access to fetch the module dependencies.
do_compile[network] = "1"

# The upstream recipe's do_compile:prepend exports GO111MODULE=off (and still
# runs), so re-export inside the task.
do_compile() {
    export GO111MODULE=on
    cd ${GO_INSTALL}
    ${GO} build -o consul ./
}

# The upstream recipe's do_install:append copies ${WORKDIR}/consul.service;
# wrynose unpacks to UNPACKDIR, so stage the file where the append expects it.
do_install:prepend() {
    install -d ${WORKDIR}
    cp ${UNPACKDIR}/consul.service ${WORKDIR}/
}

do_install() {
    install -d ${D}${bindir}
    install -m 0755 ${GO_INSTALL}consul ${D}${bindir}/consul

    install -d ${D}${systemd_unitdir}/system
    install -m 0644 ${UNPACKDIR}/consul.service ${D}${systemd_unitdir}/system/consul.service
}