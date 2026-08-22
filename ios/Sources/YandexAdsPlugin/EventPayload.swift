import Foundation

protocol PluginEventEmitter: AnyObject {
    func emit(_ eventName: String, data: [String: Any])
}

enum EventPayload {
    static func error(message: String, code: String? = nil) -> [String: Any] {
        var data: [String: Any] = ["message": message]
        if let code, !code.isEmpty {
            data["code"] = code
        }
        return data
    }

    static func impression(raw: String?) -> [String: Any] {
        guard let raw, !raw.isEmpty else {
            return [:]
        }
        return ["raw": raw]
    }
}
