package dev.vibespring.core.naming;

/**
 * The default package layout of a generated application.
 */
public final class DefaultPackageStrategy implements PackageStrategy {

    @Override
    public String entityPackage(String basePackage) {
        return basePackage + ".entity";
    }

    @Override
    public String repositoryPackage(String basePackage) {
        return basePackage + ".repository";
    }

    @Override
    public String servicePackage(String basePackage) {
        return basePackage + ".service";
    }

    @Override
    public String serviceImplPackage(String basePackage) {
        return servicePackage(basePackage) + ".impl";
    }

    @Override
    public String controllerPackage(String basePackage) {
        return basePackage + ".controller";
    }

    @Override
    public String dtoPackage(String basePackage) {
        return basePackage + ".dto";
    }

    @Override
    public String mapperPackage(String basePackage) {
        return basePackage + ".mapper";
    }

    @Override
    public String specificationPackage(String basePackage) {
        return basePackage + ".specification";
    }

    @Override
    public String queryPackage(String basePackage) {
        return basePackage + ".query";
    }

    @Override
    public String configPackage(String basePackage) {
        return basePackage + ".config";
    }

    @Override
    public String exceptionPackage(String basePackage) {
        return basePackage + ".exception";
    }
}
