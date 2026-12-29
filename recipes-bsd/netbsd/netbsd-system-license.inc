# Conservative recipe-wide license union: packages do not yet narrow this by component.
# Keep upstream attribution notices as well as the principal third-party license texts.
LICENSE = "0BSD AND BSD-2-Clause AND BSD-3-Clause AND BSD-4-Clause AND ISC AND MIT \
           AND HPND AND Beerware AND Zlib AND bzip2-1.0.6 AND NTP AND OLDAP-2.8 \
           AND Apache-2.0 AND CDDL-1.0 AND MPL-2.0 AND CPL-1.0 \
           AND GPL-2.0-only AND GPL-2.0-or-later AND LGPL-2.0-or-later AND LGPL-2.1-or-later \
           AND (EPL-2.0 OR IPL-1.0) AND (Apache-2.0 OR CC0-1.0) \
           AND LicenseRef-NetBSD-notices AND LicenseRef-OpenSSH AND LicenseRef-IPFilter \
           AND LicenseRef-PD AND ${NETBSD_FIRMWARE_LICENSE}"

NO_GENERIC_LICENSE[NetBSD-notices] = "share/legal/COPYRIGHT"
NO_GENERIC_LICENSE[OpenSSH] = "crypto/external/bsd/openssh/dist/LICENCE"
NO_GENERIC_LICENSE[IPFilter] = "external/bsd/ipf/dist/IPFILTER.LICENCE"
NO_GENERIC_LICENSE[PD] = "external/public-domain/tz/dist/LICENSE"

LIC_FILES_CHKSUM = " \
    file://share/legal/COPYRIGHT;md5=a26b51b6c4043b85d9cebd9d156cf871 \
    file://distrib/notes/common/legal.common;md5=97ace77a553b1ae34525d9acd6534637 \
    file://sbin/init/init.c;beginline=3;endline=33;md5=9424851c8abc237c8cadeab3bdb71afe \
    file://lib/libcrypt/md5crypt.c;beginline=3;endline=14;md5=2d3901b25dbea19320117927205b5726 \
    file://external/apache2/argon2/dist/phc-winner-argon2/LICENSE;md5=3f577d9446ded914cd9f8f0ae099a45a \
    file://external/bsd/dhcpcd/dist/LICENSE;md5=4dda5beb433a809f2e0aeffbf9da3d91 \
    file://external/bsd/am-utils/dist/COPYING;md5=4f1e0054fbe7931ba2bd1ab540ba751e \
    file://external/mit/expat/dist/COPYING;md5=f4fedd6116da0e171f7cb4d2923d7ac2 \
    file://external/gpl2/groff/dist/COPYING;md5=8ef380476f642c20ebf40fecb0add2ec \
    file://external/gpl2/groff/dist/LICENSE;md5=ac030ca51ecd331689941c3b12558a92 \
    file://external/gpl2/lvm2/dist/COPYING.LIB;md5=fbc093901857fcd118f065f900982c24 \
    file://external/gpl2/gettext/dist/gettext-runtime/intl/COPYING.LIB-2.0;md5=7b428b2381b89ee88c1dfaf0b653bc4b \
    file://external/cddl/osnet/dist/OPENSOLARIS.LICENSE;md5=7087caaf1dc8a2856585619f4a787faa \
    file://crypto/external/apache2/openssl/dist/LICENSE.txt;md5=c75985e733726beaba57bc5253e96d04 \
    file://crypto/external/bsd/openssh/dist/LICENCE;md5=e2fed575fd97045f859a4f641c16006e \
    file://crypto/external/bsd/heimdal/dist/LICENSE;md5=2580e0b4d85feafcd5c339f5be3c8229 \
    file://crypto/external/cpl/trousers/dist/LICENSE;md5=8031b2ae48ededc9b982c08620573426 \
    file://crypto/external/cpl/tpm-tools/dist/LICENSE;md5=059e8cd6165cb4c31e351f2b69388fd9 \
    file://external/ibm-public/postfix/dist/LICENSE;md5=b181651ad99a7dc4cc8c4ce2f491ed1a \
    file://external/bsd/openldap/dist/LICENSE;md5=153d07ef052c4a37a8fac23bc6031972 \
    file://external/bsd/bzip2/dist/LICENSE;md5=1e5cffe65fc786f83a11a4b225495c0b \
    file://external/bsd/ntp/dist/COPYRIGHT;md5=2311915f6d5142b06395231b0ffeaf29 \
    file://external/bsd/ipf/dist/IPFILTER.LICENCE;md5=f3b3aa5ca0d1cb340bade1f00f2a2690 \
    file://external/mpl/bind/dist/LICENSE;md5=5e88fadfcf1f7b75aec7c59e98e8aa50 \
    file://external/public-domain/xz/dist/COPYING.0BSD;md5=0672c210ce80c83444339b9aa31fee2f \
    file://external/public-domain/tz/dist/LICENSE;md5=c679c9d6b02bc2757b3eaf8f53c43fba \
    file://external/historical/nawk/dist/LICENSE;md5=2297f1fc5d91aa55090c2fe11c064a84 \
    file://external/bsd/zstd/dist/LICENSE;md5=0822a32f7acdbe013606746641746ee8 \
    file://external/bsd/ppp/dist/COPYING;md5=aee7726dd4d7c2ac881859e6f1992e00 \
    file://external/bsd/ppp/dist/LICENSE.BSD;md5=3775480a712fc46a69647678acb234cb \
    file://external/bsd/ppp/dist/LICENSE.GPL-2;md5=b234ee4d69f5fce4486a80fdaf4a4263 \
    file://common/dist/zlib/zlib.h;beginline=3;endline=31;md5=ffa59294cd567536812c31af234f882c \
"

# Binary firmware has vendor-specific redistribution terms, not the base BSD license.
NETBSD_FIRMWARE_LICENSE = " \
    LicenseRef-amdgpu AND LicenseRef-athn AND LicenseRef-otus \
    AND LicenseRef-bcm43xx AND LicenseRef-bwfm AND LicenseRef-rtwn AND LicenseRef-urtwn \
    AND LicenseRef-ipw2100 AND LicenseRef-ipw2200 AND LicenseRef-nvidia \
    AND LicenseRef-qat AND LicenseRef-ral AND LicenseRef-rum AND LicenseRef-run AND LicenseRef-zyd \
    AND LicenseRef-iwl3945 AND LicenseRef-iwl100 AND LicenseRef-iwl1000 \
    AND LicenseRef-iwl105 AND LicenseRef-iwl3160 AND LicenseRef-iwl3168 \
    AND LicenseRef-iwl4965 AND LicenseRef-iwl6000 AND LicenseRef-iwl8000 \
"
NO_GENERIC_LICENSE[amdgpu] = "external/amdgpu-firmware/amdgpu/dist/LICENSE.amdgpu"
NO_GENERIC_LICENSE[athn] = "external/atheros/athn/dist/athn-license"
NO_GENERIC_LICENSE[otus] = "external/atheros/otus/dist/otus-license"
NO_GENERIC_LICENSE[bcm43xx] = "external/broadcom/bcm43xx/LICENCE.broadcom_bcm43xx"
NO_GENERIC_LICENSE[bwfm] = "external/broadcom/bwfm/dist/LICENCE.broadcom_bcm43xx"
NO_GENERIC_LICENSE[rtwn] = "external/realtek/rtwn/dist/Realtek-Firmware-License.txt"
NO_GENERIC_LICENSE[urtwn] = "external/realtek/urtwn/dist/Realtek-Firmware-License.txt"
NO_GENERIC_LICENSE[ipw2100] = "external/intel-fw-eula/ipw2100/dist/LICENSE"
NO_GENERIC_LICENSE[ipw2200] = "external/intel-fw-eula/ipw2200/dist/LICENSE.ipw2200-fw"
NO_GENERIC_LICENSE[nvidia] = "external/nvidia-firmware/nouveau/dist/LICENCE.nvidia"
NO_GENERIC_LICENSE[qat] = "sys/dev/microcode/qat/qat-license"
NO_GENERIC_LICENSE[ral] = "sys/dev/microcode/ral/ral-license"
NO_GENERIC_LICENSE[rum] = "sys/dev/microcode/rum/rum-license"
NO_GENERIC_LICENSE[run] = "sys/dev/microcode/run/run-license"
NO_GENERIC_LICENSE[zyd] = "sys/dev/microcode/zyd/zd1211-license"
# Identical Intel license texts are represented once; all installed variants are checked below.
NO_GENERIC_LICENSE[iwl3945] = "external/intel-fw-public/ipw3945/dist/LICENSE.iwlwifi-3945-ucode"
NO_GENERIC_LICENSE[iwl100] = "external/intel-fw-public/iwl100/dist/LICENSE.iwlwifi-100-ucode"
NO_GENERIC_LICENSE[iwl1000] = "external/intel-fw-public/iwl1000/dist/LICENSE.iwlwifi-1000-ucode"
NO_GENERIC_LICENSE[iwl105] = "external/intel-fw-public/iwl105/dist/LICENSE.iwlwifi-105-ucode"
NO_GENERIC_LICENSE[iwl3160] = "external/intel-fw-public/iwl3160/dist/LICENSE.iwlwifi-3160-ucode"
NO_GENERIC_LICENSE[iwl3168] = "external/intel-fw-public/iwl3168/dist/LICENSE.iwlwifi-3168-ucode"
NO_GENERIC_LICENSE[iwl4965] = "external/intel-fw-public/iwl4965/dist/LICENSE.iwlwifi-4965-ucode"
NO_GENERIC_LICENSE[iwl6000] = "external/intel-fw-public/iwl6000/dist/LICENSE.iwlwifi-6000-ucode"
NO_GENERIC_LICENSE[iwl8000] = "external/intel-fw-public/iwl8000/dist/LICENSE.iwlwifi-8000-ucode"
LIC_FILES_CHKSUM += " \
    file://external/amdgpu-firmware/amdgpu/dist/LICENSE.amdgpu;md5=d357524f5099e2a3db3c1838921c593f \
    file://external/atheros/athn/dist/athn-license;md5=ffe32233840577bc872373591ef52cac \
    file://external/atheros/otus/dist/otus-license;md5=77e11dbbea3af3a795ff529b7abcba65 \
    file://external/broadcom/bcm43xx/LICENCE.broadcom_bcm43xx;md5=c4414083b69cd317e1351385d3a8db82 \
    file://external/broadcom/bwfm/dist/LICENCE.broadcom_bcm43xx;md5=3160c14df7228891b868060e1951dfbc \
    file://external/realtek/rtwn/dist/Realtek-Firmware-License.txt;md5=9590c633f1c19a55a2b128dfb1098664 \
    file://external/realtek/urtwn/dist/Realtek-Firmware-License.txt;md5=50613dbd16310245af76e613d0476f5e \
    file://external/intel-fw-eula/ipw2100/dist/LICENSE;md5=9a4d5eace73629ace8724d7179ec19a9 \
    file://external/intel-fw-eula/ipw2200/dist/LICENSE.ipw2200-fw;md5=11963afae1fb1117b86fde8187152b9a \
    file://external/nvidia-firmware/nouveau/dist/LICENCE.nvidia;md5=4428a922ed3ba2ceec95f076a488ce07 \
    file://sys/dev/microcode/qat/qat-license;md5=68845bb16863d761cc341ae63f1e5182 \
    file://sys/dev/microcode/ral/ral-license;md5=9a1b8990d6127f7af631e118676c2295 \
    file://sys/dev/microcode/rum/rum-license;md5=9900e857f74b6093a4cbeb3d9be288a5 \
    file://sys/dev/microcode/run/run-license;md5=7eb0e4f3093740ec2d305d592554b1ef \
    file://sys/dev/microcode/zyd/zd1211-license;md5=168e230d7842c9157f382076d56a44e9 \
    file://external/intel-fw-public/ipw3945/dist/LICENSE.iwlwifi-3945-ucode;md5=563a583f14eb1a1277f6267ab977c3c6 \
    file://external/intel-fw-public/iwl100/dist/LICENSE.iwlwifi-100-ucode;md5=311cc823df5b1be4f00fbf0f17d96a6b \
    file://external/intel-fw-public/iwl1000/dist/LICENSE.iwlwifi-1000-ucode;md5=aa2bfb02c7e0712680334b9f47f8dc61 \
    file://external/intel-fw-public/iwl105/dist/LICENSE.iwlwifi-105-ucode;md5=11545778abf78c43d7644d4f171ea1c7 \
    file://external/intel-fw-public/iwl135/dist/LICENSE.iwlwifi-135-ucode;md5=11545778abf78c43d7644d4f171ea1c7 \
    file://external/intel-fw-public/iwl2000/dist/LICENSE.iwlwifi-2000-ucode;md5=11545778abf78c43d7644d4f171ea1c7 \
    file://external/intel-fw-public/iwl2030/dist/LICENSE.iwlwifi-2030-ucode;md5=11545778abf78c43d7644d4f171ea1c7 \
    file://external/intel-fw-public/iwl3160/dist/LICENSE.iwlwifi-3160-ucode;md5=9e7d8bea77612d7cc7d9e9b54b623062 \
    file://external/intel-fw-public/iwl3168/dist/LICENSE.iwlwifi-3168-ucode;md5=04c608976e08d0a99dee65f77b807848 \
    file://external/intel-fw-public/iwl4965/dist/LICENSE.iwlwifi-4965-ucode;md5=93c9ab6bcb362382c9c9ca63b31892f0 \
    file://external/intel-fw-public/iwl5000/dist/LICENSE.iwlwifi-5000-ucode;md5=93c9ab6bcb362382c9c9ca63b31892f0 \
    file://external/intel-fw-public/iwl5150/dist/LICENSE.iwlwifi-5150-ucode;md5=93c9ab6bcb362382c9c9ca63b31892f0 \
    file://external/intel-fw-public/iwl6000/dist/LICENSE.iwlwifi-6000-ucode;md5=37994100589adb2b45d4dac1b16a5939 \
    file://external/intel-fw-public/iwl6005/dist/LICENSE.iwlwifi-6000g2a-ucode;md5=11545778abf78c43d7644d4f171ea1c7 \
    file://external/intel-fw-public/iwl6030/dist/LICENSE.iwlwifi-6000g2b-ucode;md5=11545778abf78c43d7644d4f171ea1c7 \
    file://external/intel-fw-public/iwl6050/dist/LICENSE.iwlwifi-6050-ucode;md5=311cc823df5b1be4f00fbf0f17d96a6b \
    file://external/intel-fw-public/iwl7260/dist/LICENSE.iwlwifi-7260-ucode;md5=9e7d8bea77612d7cc7d9e9b54b623062 \
    file://external/intel-fw-public/iwl7265/dist/LICENSE.iwlwifi-7265-ucode;md5=9e7d8bea77612d7cc7d9e9b54b623062 \
    file://external/intel-fw-public/iwl8000/dist/LICENSE.iwlwifi-8000-ucode;md5=6be108908c4a1ef2381045f49cd4f89e \
    file://external/intel-fw-public/iwl8265/dist/LICENSE.iwlwifi-8265-ucode;md5=6be108908c4a1ef2381045f49cd4f89e \
"
