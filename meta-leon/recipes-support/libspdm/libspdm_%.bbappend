# libspdm has no SPARC port. Its EXTRA_OECMAKE calls get_spdm_multiarch(),
# which raises a parse-time bb.error for any architecture outside its map, so
# COMPATIBLE_HOST alone is not enough -- the value has to be replaced outright
# to stop it being expanded.
COMPATIBLE_HOST:sparc = "null"
EXTRA_OECMAKE:sparc = ""
