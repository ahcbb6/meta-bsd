local ucl = require("ucl")
local parser = ucl.parser()
local ok, err = parser:parse_file(arg[1])
if not ok then
    error(err)
end
io.write(ucl.to_format(parser:get_object(), "json"))
