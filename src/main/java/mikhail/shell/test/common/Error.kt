package mikhail.shell.test.common

interface Error

enum class FileError: Error {
    NAME_NOT_VALID,
    NOT_FOUND,
    EMPTY,
    LARGE,
    NOT_SUPPORTED,
    NOT_VALID
}