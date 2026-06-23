var exec = require('cordova/exec');

exports.flush = function (success, error) {
    exec(success || function () { }, error || function () { }, "CookieFlush", "flush", []);
};
